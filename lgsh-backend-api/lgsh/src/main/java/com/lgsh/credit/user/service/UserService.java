package com.lgsh.credit.user.service;

import com.lgsh.credit.company.service.CompanySettingsService;
import com.lgsh.credit.user.dto.UserCreateRequest;
import com.lgsh.credit.user.dto.UserResponse;
import com.lgsh.credit.user.mapper.UserMapper;
import com.lgsh.global.common.exception.BusinessException;
import com.lgsh.global.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * [User Service] 사용자 도메인 비즈니스 로직
 * SP 호출 방식으로 구현
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CompanySettingsService companySettingsService;
    private final UserQueryService userQueryService;

    /**
     * [API-USER-CREATE] 신규 사용자 등록 (SP 호출)
     *
     * @param request 사용자 등록 요청 DTO
     * @param regUserId 등록자 ID
     * @return 생성된 사용자 ID
     */
    @Transactional
    public String createUser(UserCreateRequest request, String regUserId) {
        log.info("[User] 신규 사용자 등록 시도: ID={}, Email={}", request.getUserId(), request.getEmail());

        // 비밀번호 암호화 (BCrypt)
        String encodedPassword = passwordEncoder.encode(request.getUserPwd());

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("userId", request.getUserId());
        params.put("userNm", request.getUserNm());
        params.put("userPwd", encodedPassword);
        params.put("companyId", request.getCompanyId());
        params.put("roleId", request.getRoleId());
        params.put("email", request.getEmail());
        params.put("telNo", request.getTelNo());
        params.put("useYn", request.getUseYn() != null ? request.getUseYn() : "Y");
        params.put("regUserId", regUserId);

        // SP 호출
        userMapper.insertUser(params);

        // 결과 처리 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[User] 사용자 등록 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.DUPLICATE_USER_ID);
            } else if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
            }
            throw new BusinessException(ErrorCode.USER_CREATE_FAILED);
        }

        log.info("[User] 사용자 등록 완료: {}", request.getUserId());
        return request.getUserId();
    }

    /**
     * [API-USER-UPDATE] 사용자 정보 수정 (SP 호출)
     *
     * @param userId 수정할 사용자 ID
     * @param request 수정 요청 DTO
     * @param updUserId 수정자 ID
     */
    @Transactional
    public void updateUser(String userId, UserCreateRequest request, String updUserId) {
        log.info("[User] 사용자 정보 수정 시도: ID={}", userId);

        // 사용자 승인(useYn: N -> Y) 시 라이선스 체크
        String newUseYn = request.getUseYn() != null ? request.getUseYn() : "Y";
        if ("Y".equals(newUseYn)) {
            // 현재 사용자 상태 조회
            UserResponse currentUser = userQueryService.getUser(userId);
            // 현재 비활성(N) 상태에서 활성(Y)으로 변경되는 경우 라이선스 체크
            if ("N".equals(currentUser.getUseYn())) {
                String companyId = request.getCompanyId() != null ? request.getCompanyId() : currentUser.getCompanyId();
                log.info("[User] 사용자 승인 시도 - 라이선스 체크: userId={}, companyId={}", userId, companyId);
                companySettingsService.checkLicense(companyId);
            }
        }

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("userNm", request.getUserNm());
        params.put("companyId", request.getCompanyId());
        params.put("roleId", request.getRoleId());
        params.put("email", request.getEmail());
        params.put("telNo", request.getTelNo());
        params.put("useYn", newUseYn);
        params.put("updUserId", updUserId);

        // SP 호출
        userMapper.updateUser(params);

        // 결과 처리 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[User] 사용자 수정 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            } else if (resultCode != null && resultCode == -2) {
                throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
            }
            throw new BusinessException(ErrorCode.USER_UPDATE_FAILED);
        }

        log.info("[User] 사용자 정보 수정 완료: {}", userId);
    }

    /**
     * [API-USER-DELETE] 사용자 삭제 (SP 호출)
     *
     * @param userId 삭제할 사용자 ID
     * @param delUserId 삭제자 ID
     */
    @Transactional
    public void deleteUser(String userId, String delUserId) {
        log.info("[User] 사용자 삭제 시도: ID={}", userId);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("delUserId", delUserId);

        // SP 호출
        userMapper.deleteUser(params);

        // 결과 처리 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[User] 사용자 삭제 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.USER_DELETE_FAILED);
        }

        log.info("[User] 사용자 삭제 완료: {}", userId);
    }

    /**
     * [API-USER-RESET-PWD] 비밀번호 초기화 (SP 호출)
     *
     * @param userId 사용자 ID
     * @param updUserId 수정자 ID
     * @return 초기화된 임시 비밀번호
     */
    @Transactional
    public String resetPassword(String userId, String updUserId) {
        log.info("[User] 비밀번호 초기화 시도: ID={}", userId);

        // 임시 비밀번호 생성 (8자리)
        String tempPassword = generateTempPassword();
        String encodedPassword = passwordEncoder.encode(tempPassword);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("newPwd", encodedPassword);
        params.put("updUserId", updUserId);

        // SP 호출
        userMapper.resetPassword(params);

        // 결과 처리 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[User] 비밀번호 초기화 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.PASSWORD_RESET_FAILED);
        }

        log.info("[User] 비밀번호 초기화 완료: {}", userId);
        return tempPassword;
    }

    /**
     * [API-USER-UNLOCK] 계정 잠금 해제 (SP 호출)
     *
     * @param userId 사용자 ID
     * @param updUserId 수정자 ID
     */
    @Transactional
    public void unlockAccount(String userId, String updUserId) {
        log.info("[User] 계정 잠금 해제 시도: ID={}", userId);

        // SP 호출 파라미터 구성
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("updUserId", updUserId);

        // SP 호출
        userMapper.unlockAccount(params);

        // 결과 처리 (Oracle NUMBER -> BigDecimal로 올 수 있으므로 Number로 받음)
        Object resultCodeObj = params.get("resultCode");
        Integer resultCode = resultCodeObj != null ? ((Number) resultCodeObj).intValue() : null;
        String resultMsg = (String) params.get("resultMsg");

        if (resultCode == null || resultCode != 0) {
            log.error("[User] 계정 잠금 해제 실패: code={}, msg={}", resultCode, resultMsg);
            if (resultCode != null && resultCode == -1) {
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            throw new BusinessException(ErrorCode.ACCOUNT_UNLOCK_FAILED);
        }

        log.info("[User] 계정 잠금 해제 완료: {}", userId);
    }

    /**
     * 임시 비밀번호 생성 (영문 대소문자 + 숫자 8자리)
     */
    private String generateTempPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder sb = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
