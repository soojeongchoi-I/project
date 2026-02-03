package com.lgsh.credit.auth.service;

import com.lgsh.credit.auth.dto.LoginRequest;
import com.lgsh.credit.auth.dto.LoginResponse;
import com.lgsh.credit.auth.dto.TokenResponse;
import com.lgsh.credit.company.mapper.CompanyMapper;
import com.lgsh.credit.config.service.SysConfigService;
import com.lgsh.credit.user.mapper.UserMapper;
import com.lgsh.credit.user.vo.UserVO;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import com.lgsh.global.security.jwt.JwtProvider;
import com.lgsh.global.security.log.service.SecurityLogService;
import com.lgsh.global.security.service.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * [Auth Service] 인증/인가 핵심 비즈니스 로직 (Redis 적용 완료)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final RedisTemplate<String, String> redisTemplate; // redis 사용
    private final CustomUserDetailsService userDetailsService; // 토큰 갱신 시 DB 조회용
    private final UserMapper userMapper; // 사용자 정보 조회용
    private final SecurityLogService securityLogService; // 보안 로그 서비스
    private final LoginFailureService loginFailureService; // 로그인 실패 처리 서비스
    private final CompanyMapper companyMapper; // 원청사 계약 상태 조회용
    private final SysConfigService sysConfigService; // 환경설정 조회용

    /**
     * [API-AUTH-LOGIN] 로그인: 인증 후 토큰 발급 및 Redis 저장
     * - 계정 잠금 여부 확인
     * - 원청사 계약 상태 확인 (만료/미시작/비활성화 시 차단)
     * - 로그인 실패 시 실패 횟수 증가 및 최대 횟수 초과 시 계정 잠금
     * - 로그인 성공 시 실패 횟수 초기화
     * - 접속 로그 및 인증 토큰 기록
     * - 계약 만료 임박 시 경고 정보 포함
     */
    @Transactional
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        log.info("[Auth] 로그인 시도: {}", request.getUserId());

        // 0. 사용자 존재 여부 및 계정 잠금 상태 확인
        UserVO existingUser = userMapper.findByUserId(request.getUserId()).orElse(null);
        if (existingUser != null && "Y".equals(existingUser.getAccountLockYn())) {
            log.warn("[Auth] 로그인 실패 (계정 잠금 상태): {}", request.getUserId());
            // 로그인 실패 접속 로그 기록
            securityLogService.logLoginAccess(request.getUserId(), httpRequest, false);
            // 로그인 이력 기록 (TB_USER_LOGIN_HIST)
            securityLogService.saveLoginHist(request.getUserId(), httpRequest, false, "계정 잠금 상태");
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
        }

        try {
            // 1. ID/PW 인증 수행
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUserId(), request.getPassword())
            );

            // 2. 로그인 성공 시 실패 횟수 초기화 및 마지막 로그인 일시 갱신
            userMapper.resetFailLoginCnt(request.getUserId());

            // 3. 사용자 상세 정보 조회 (회사명, 권한명 포함)
            UserVO userVO = userMapper.findByUserIdWithDetail(request.getUserId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_FAILED));

            // 4. 원청사 계약 상태 확인 및 경고 정보 생성
            LoginResponse.ContractWarningDto contractWarning = checkContractStatus(
                    userVO.getCompanyId(), request.getUserId(), httpRequest);

            // 5. 토큰 생성
            String accessToken = jwtProvider.createAccessToken(authentication);
            String refreshToken = jwtProvider.createRefreshToken(request.getUserId());

            // 6. Redis에 Refresh Token 저장 (Key: "RT:{userId}", Value: refreshToken, 7일 유지)
            redisTemplate.opsForValue().set(
                    "RT:" + request.getUserId(),
                    refreshToken,
                    7, // 7일 (프로젝트 정책에 따라 변경 가능)
                    TimeUnit.DAYS
            );

            LoginResponse.UserInfoDto userInfo = LoginResponse.UserInfoDto.builder()
                    .userId(userVO.getUserId())
                    .userNm(userVO.getUserNm())
                    .email(userVO.getEmail())
                    .roleId(userVO.getRoleId())
                    .roleNm(userVO.getRoleNm())
                    .companyId(userVO.getCompanyId())
                    .companyNm(userVO.getCompanyNm())
                    .build();

            log.info("[Auth] 로그인 성공 및 Redis 저장 완료: {}", request.getUserId());

            // 7. 보안 로그 기록 (비동기)
            // 7-1. 접속 로그 기록 (TB_SYS_ACCESS_LOG)
            securityLogService.logLoginAccess(request.getUserId(), httpRequest, true);

            // 7-2. 로그인 이력 기록 (TB_USER_LOGIN_HIST)
            securityLogService.saveLoginHist(request.getUserId(), httpRequest, true, null);

            // 7-3. 인증 토큰 저장 (TB_AUTH_TOKEN)
            String deviceInfo = httpRequest.getHeader("User-Agent");
            LocalDateTime expireDt = LocalDateTime.now().plusDays(7); // Refresh Token 만료일
            securityLogService.saveAuthToken(refreshToken, request.getUserId(), deviceInfo, expireDt);

            return LoginResponse.builder()
                    .grantType("Bearer")
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .accessTokenExpiresIn(jwtProvider.getAccessTokenValidityInMilliseconds())
                    .user(userInfo)
                    .contractWarning(contractWarning)
                    .build();

        } catch (BadCredentialsException e) {
            log.warn("[Auth] 로그인 실패 (비밀번호 불일치): {}", request.getUserId());

            // 로그인 실패 횟수 증가 처리 (별도 트랜잭션)
            loginFailureService.handleLoginFailure(request.getUserId());

            // 로그인 실패 접속 로그 기록
            securityLogService.logLoginAccess(request.getUserId(), httpRequest, false);
            // 로그인 이력 기록 (TB_USER_LOGIN_HIST)
            securityLogService.saveLoginHist(request.getUserId(), httpRequest, false, "비밀번호 불일치");

            throw new BusinessException(ErrorCode.AUTH_FAILED);
        } catch (LockedException e) {
            log.warn("[Auth] 로그인 실패 (계정 잠금): {}", request.getUserId());
            // 로그인 실패 접속 로그 기록
            securityLogService.logLoginAccess(request.getUserId(), httpRequest, false);
            // 로그인 이력 기록 (TB_USER_LOGIN_HIST)
            securityLogService.saveLoginHist(request.getUserId(), httpRequest, false, "계정 잠금");
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED);
        }
    }

    /**
     * 원청사 계약 상태 확인
     * - 계약 만료/미시작/비활성화 시 예외 발생
     * - 계약 만료 임박 시 경고 정보 반환
     */
    private LoginResponse.ContractWarningDto checkContractStatus(
            String companyId, String userId, HttpServletRequest httpRequest) {

        if (companyId == null || companyId.isEmpty()) {
            log.debug("[Auth] 원청사 없음, 계약 체크 스킵: {}", userId);
            return null;
        }

        Map<String, Object> contractInfo = companyMapper.selectContractStatusForLogin(companyId);
        if (contractInfo == null) {
            log.warn("[Auth] 원청사 정보 조회 실패: companyId={}", companyId);
            return null;
        }

        String contractStatus = (String) contractInfo.get("contractStatus");
        String contractEndDt = (String) contractInfo.get("contractEndDt");

        // daysUntilExpiry는 Oracle에서 NUMBER로 반환되므로 BigDecimal 처리
        Object daysObj = contractInfo.get("daysUntilExpiry");
        int daysUntilExpiry = 9999;
        if (daysObj instanceof BigDecimal) {
            daysUntilExpiry = ((BigDecimal) daysObj).intValue();
        } else if (daysObj instanceof Number) {
            daysUntilExpiry = ((Number) daysObj).intValue();
        }

        // 계약 상태별 처리
        switch (contractStatus) {
            case "INACTIVE":
                log.warn("[Auth] 로그인 실패 (원청사 비활성화): userId={}, companyId={}", userId, companyId);
                securityLogService.logLoginAccess(userId, httpRequest, false);
                securityLogService.saveLoginHist(userId, httpRequest, false, "원청사 비활성화");
                throw new BusinessException(ErrorCode.CONTRACT_COMPANY_INACTIVE);

            case "NOT_STARTED":
                log.warn("[Auth] 로그인 실패 (계약 미시작): userId={}, companyId={}", userId, companyId);
                securityLogService.logLoginAccess(userId, httpRequest, false);
                securityLogService.saveLoginHist(userId, httpRequest, false, "계약 미시작");
                throw new BusinessException(ErrorCode.CONTRACT_NOT_STARTED);

            case "EXPIRED":
                log.warn("[Auth] 로그인 실패 (계약 만료): userId={}, companyId={}", userId, companyId);
                securityLogService.logLoginAccess(userId, httpRequest, false);
                securityLogService.saveLoginHist(userId, httpRequest, false, "계약 만료");
                throw new BusinessException(ErrorCode.CONTRACT_EXPIRED);

            case "ACTIVE":
                // 계약 경고 체크
                if (sysConfigService.isContractWarningEnabled()) {
                    int warningDays = sysConfigService.getContractWarningDays();
                    if (daysUntilExpiry <= warningDays && daysUntilExpiry >= 0) {
                        log.info("[Auth] 계약 만료 임박 경고: userId={}, companyId={}, daysUntilExpiry={}",
                                userId, companyId, daysUntilExpiry);

                        String message = String.format(
                                "계약 만료까지 %d일 남았습니다. 계약 갱신을 위해 관리자에게 문의해 주세요.",
                                daysUntilExpiry);

                        return LoginResponse.ContractWarningDto.builder()
                                .showWarning(true)
                                .daysUntilExpiry(daysUntilExpiry)
                                .contractEndDt(contractEndDt)
                                .message(message)
                                .build();
                    }
                }
                break;
        }

        return null;
    }

    /**
     * [API-AUTH-LOGOUT] 로그아웃: Refresh Token 삭제 및 Access Token 블랙리스트 처리
     * - 접속 로그 기록
     * - 인증 토큰 삭제
     */
    @Transactional
    public void logout(String accessToken, String userId, HttpServletRequest httpRequest) {
        log.info("[Auth] 로그아웃 시도: {}", userId);

        // 1. Redis에서 Refresh Token 가져오기 (DB 토큰 삭제용)
        String refreshToken = redisTemplate.opsForValue().get("RT:" + userId);

        // 2. Redis에서 Refresh Token 삭제 (재발급 불가하게 만듦)
        if (refreshToken != null) {
            redisTemplate.delete("RT:" + userId);
            // DB에서 인증 토큰 삭제 (TB_AUTH_TOKEN)
            securityLogService.removeAuthToken(refreshToken);
        }

        // 3. Access Token 남은 유효시간 계산
        long expiration = jwtProvider.getExpiration(accessToken);
        long now = System.currentTimeMillis();
        long remainingTime = expiration - now;

        // 4. 남은 시간만큼 Redis에 블랙리스트 등록 (Key: "BL:{accessToken}", Value: "logout")
        if (remainingTime > 0) {
            redisTemplate.opsForValue().set(
                    "BL:" + accessToken,
                    "logout",
                    remainingTime,
                    TimeUnit.MILLISECONDS
            );
        }

        // 5. 로그아웃 접속 로그 기록 (TB_SYS_ACCESS_LOG)
        securityLogService.logLogoutAccess(userId, httpRequest);

        log.info("[Auth] 로그아웃 완료 (Blacklist 등록): {}", userId);
    }

    /**
     * [API-AUTH-REFRESH] 토큰 갱신: Refresh Token 검증 후 재발급 (DB 조회 방식)
     */
    @Transactional
    public TokenResponse reissue(String requestRefreshToken) {
        
        // 1. Refresh Token 유효성 검사 (형식, 만료 여부 등)
        if (!jwtProvider.validateToken(requestRefreshToken)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        // 2. 토큰에서 사용자 ID 추출
        String userId = jwtProvider.getUserId(requestRefreshToken);

        // 3. Redis에 저장된 Refresh Token 가져오기
        String savedRefreshToken = redisTemplate.opsForValue().get("RT:" + userId);

        // 4. Redis에 없거나(만료/로그아웃), 요청값과 다르면 에러
        if (savedRefreshToken == null || !savedRefreshToken.equals(requestRefreshToken)) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        }

        // 5. DB에서 최신 유저 정보(권한 포함) 가져오기 ★ 핵심 수정 사항
        UserDetails userDetails = userDetailsService.loadUserByUsername(userId);

        // 6. 새 인증 객체 생성
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());

        // 7. 새로운 토큰 쌍(Access/Refresh) 발급
        String newAccessToken = jwtProvider.createAccessToken(authentication);
        String newRefreshToken = jwtProvider.createRefreshToken(userId);

        // 8. Redis 정보 갱신 (기존 것 덮어쓰기)
        redisTemplate.opsForValue().set(
                "RT:" + userId,
                newRefreshToken,
                7,
                TimeUnit.DAYS
        );

        log.info("[Auth] 토큰 갱신 완료: {}", userId);

        return TokenResponse.builder()
                .grantType("Bearer")
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .accessTokenExpiresIn(jwtProvider.getAccessTokenValidityInMilliseconds())
                .build();
    }
}