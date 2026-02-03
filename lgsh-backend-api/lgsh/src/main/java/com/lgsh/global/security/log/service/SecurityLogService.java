package com.lgsh.global.security.log.service;

import com.lgsh.global.security.log.mapper.SecurityLogMapper;
import com.lgsh.global.security.log.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 보안 로그 서비스
 * - 접속 로그, 인증 토큰, 감사 로그, 비밀번호 이력, 최근 조회 이력 관리
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SecurityLogService {

    private final SecurityLogMapper securityLogMapper;

    // ==================== 접속 로그 (TB_SYS_ACCESS_LOG) ====================

    /**
     * 로그인 접속 로그 기록 (비동기)
     */
    @Async
    @Transactional
    public void logLoginAccess(String userId, HttpServletRequest request, boolean success) {
        try {
            AccessLogVO vo = AccessLogVO.builder()
                    .userId(userId)
                    .accessDt(LocalDateTime.now())
                    .accessIp(getClientIp(request))
                    .requestUrl("/api/auth/login")
                    .requestMethod("POST")
                    .responseStatus(success ? 200 : 401)
                    .userAgent(request.getHeader("User-Agent"))
                    .regUserId(userId != null ? userId : "SYSTEM")
                    .updUserId(userId != null ? userId : "SYSTEM")
                    .build();

            securityLogMapper.insertAccessLog(vo);
            log.debug("[SecurityLog] 로그인 접속 로그 기록 완료: userId={}, success={}", userId, success);
        } catch (Exception e) {
            log.error("[SecurityLog] 로그인 접속 로그 기록 실패: userId={}", userId, e);
        }
    }

    /**
     * 로그아웃 접속 로그 기록 (비동기)
     */
    @Async
    @Transactional
    public void logLogoutAccess(String userId, HttpServletRequest request) {
        try {
            AccessLogVO vo = AccessLogVO.builder()
                    .userId(userId)
                    .accessDt(LocalDateTime.now())
                    .accessIp(getClientIp(request))
                    .requestUrl("/api/auth/logout")
                    .requestMethod("POST")
                    .responseStatus(200)
                    .userAgent(request.getHeader("User-Agent"))
                    .regUserId(userId)
                    .updUserId(userId)
                    .build();

            securityLogMapper.insertAccessLog(vo);
            log.debug("[SecurityLog] 로그아웃 접속 로그 기록 완료: userId={}", userId);
        } catch (Exception e) {
            log.error("[SecurityLog] 로그아웃 접속 로그 기록 실패: userId={}", userId, e);
        }
    }

    /**
     * 일반 API 접속 로그 기록 (비동기)
     */
    @Async
    @Transactional
    public void logApiAccess(String userId, HttpServletRequest request,
                             int responseStatus, long processingTime) {
        try {
            AccessLogVO vo = AccessLogVO.builder()
                    .userId(userId)
                    .accessDt(LocalDateTime.now())
                    .accessIp(getClientIp(request))
                    .requestUrl(request.getRequestURI())
                    .requestMethod(request.getMethod())
                    .responseStatus(responseStatus)
                    .processingTime(processingTime)
                    .userAgent(request.getHeader("User-Agent"))
                    .regUserId(userId != null ? userId : "SYSTEM")
                    .updUserId(userId != null ? userId : "SYSTEM")
                    .build();

            securityLogMapper.insertAccessLog(vo);
        } catch (Exception e) {
            log.error("[SecurityLog] API 접속 로그 기록 실패: userId={}, url={}",
                    userId, request.getRequestURI(), e);
        }
    }

    // ==================== 인증 토큰 (TB_AUTH_TOKEN) ====================

    /**
     * 인증 토큰 저장 (로그인 시)
     */
    @Transactional
    public void saveAuthToken(String tokenId, String userId, String deviceInfo, LocalDateTime expireDt) {
        try {
            AuthTokenVO vo = AuthTokenVO.builder()
                    .tokenId(tokenId)
                    .userId(userId)
                    .deviceInfo(deviceInfo)
                    .expireDt(expireDt)
                    .regUserId(userId)
                    .updUserId(userId)
                    .build();

            securityLogMapper.insertAuthToken(vo);
            log.debug("[SecurityLog] 인증 토큰 저장 완료: userId={}", userId);
        } catch (Exception e) {
            log.error("[SecurityLog] 인증 토큰 저장 실패: userId={}", userId, e);
        }
    }

    /**
     * 인증 토큰 삭제 (로그아웃 시)
     */
    @Transactional
    public void removeAuthToken(String tokenId) {
        try {
            securityLogMapper.deleteAuthToken(tokenId);
            log.debug("[SecurityLog] 인증 토큰 삭제 완료: tokenId={}", tokenId);
        } catch (Exception e) {
            log.error("[SecurityLog] 인증 토큰 삭제 실패: tokenId={}", tokenId, e);
        }
    }

    /**
     * 사용자의 모든 토큰 삭제 (전체 로그아웃)
     */
    @Transactional
    public void removeAllTokensByUser(String userId) {
        try {
            int deleted = securityLogMapper.deleteAuthTokenByUserId(userId);
            log.debug("[SecurityLog] 사용자 전체 토큰 삭제 완료: userId={}, count={}", userId, deleted);
        } catch (Exception e) {
            log.error("[SecurityLog] 사용자 전체 토큰 삭제 실패: userId={}", userId, e);
        }
    }

    // ==================== 데이터 감사 로그 (TB_DATA_AUDIT_LOG) ====================

    /**
     * 데이터 변경 감사 로그 기록 (비동기)
     */
    @Async
    @Transactional
    public void logDataAudit(String tableNm, String recordId, String actionType,
                             String beforeData, String afterData,
                             String changeUserId, String changeIp) {
        try {
            DataAuditLogVO vo = DataAuditLogVO.builder()
                    .tableNm(tableNm)
                    .recordId(recordId)
                    .actionType(actionType)
                    .beforeData(beforeData)
                    .afterData(afterData)
                    .changeUserId(changeUserId)
                    .changeDt(LocalDateTime.now())
                    .changeIp(changeIp)
                    .regUserId(changeUserId)
                    .updUserId(changeUserId)
                    .build();

            securityLogMapper.insertAuditLog(vo);
            log.debug("[SecurityLog] 데이터 감사 로그 기록 완료: table={}, recordId={}, action={}",
                    tableNm, recordId, actionType);
        } catch (Exception e) {
            log.error("[SecurityLog] 데이터 감사 로그 기록 실패: table={}, recordId={}",
                    tableNm, recordId, e);
        }
    }

    // ==================== 비밀번호 변경 이력 (TB_USER_PWD_HIST) ====================

    /**
     * 비밀번호 변경 이력 저장
     */
    @Transactional
    public void savePwdHistory(String userId, String pwdHash, String changeReason) {
        try {
            UserPwdHistVO vo = UserPwdHistVO.builder()
                    .userId(userId)
                    .pwdHash(pwdHash)
                    .changeReason(changeReason)
                    .regUserId(userId)
                    .updUserId(userId)
                    .build();

            securityLogMapper.insertPwdHist(vo);
            log.debug("[SecurityLog] 비밀번호 변경 이력 저장 완료: userId={}, reason={}", userId, changeReason);
        } catch (Exception e) {
            log.error("[SecurityLog] 비밀번호 변경 이력 저장 실패: userId={}", userId, e);
        }
    }

    /**
     * 최근 사용한 비밀번호인지 확인 (기본 3개)
     */
    public List<UserPwdHistVO> getRecentPwdHistory(String userId, int limit) {
        return securityLogMapper.selectRecentPwdHist(userId, limit);
    }

    // ==================== 최근 조회 이력 (TB_USER_RECENT_VIEW) ====================

    /**
     * 최근 조회 이력 저장/갱신
     */
    @Async
    @Transactional
    public void saveRecentView(String userId, String viewType, String targetKey, String targetNm) {
        try {
            UserRecentViewVO vo = UserRecentViewVO.builder()
                    .userId(userId)
                    .viewType(viewType)
                    .targetKey(targetKey)
                    .targetNm(targetNm)
                    .viewDt(LocalDateTime.now())
                    .regUserId(userId)
                    .updUserId(userId)
                    .build();

            securityLogMapper.upsertRecentView(vo);
            log.debug("[SecurityLog] 최근 조회 이력 저장 완료: userId={}, type={}, key={}",
                    userId, viewType, targetKey);
        } catch (Exception e) {
            log.error("[SecurityLog] 최근 조회 이력 저장 실패: userId={}, type={}", userId, viewType, e);
        }
    }

    /**
     * 최근 조회 이력 조회
     */
    public List<UserRecentViewVO> getRecentViews(String userId, String viewType, int limit) {
        return securityLogMapper.selectRecentViewByUserId(userId, viewType, limit);
    }

    // ==================== 로그인 이력 (TB_USER_LOGIN_HIST) ====================

    /**
     * 로그인 이력 저장 (비동기)
     */
    @Async
    @Transactional
    public void saveLoginHist(String userId, HttpServletRequest request,
                              boolean success, String failReason) {
        try {
            UserLoginHistVO vo = UserLoginHistVO.builder()
                    .userId(userId)
                    .loginDt(LocalDateTime.now())
                    .loginIp(getClientIp(request))
                    .loginResult(success ? "SUCCESS" : "FAILED")
                    .failReason(failReason)
                    .userAgent(request.getHeader("User-Agent"))
                    .sessionId(request.getSession(false) != null ? request.getSession().getId() : null)
                    .regUserId(userId != null ? userId : "SYSTEM")
                    .updUserId(userId != null ? userId : "SYSTEM")
                    .build();

            securityLogMapper.insertLoginHist(vo);
            log.debug("[SecurityLog] 로그인 이력 저장 완료: userId={}, result={}", userId, success ? "SUCCESS" : "FAILED");
        } catch (Exception e) {
            log.error("[SecurityLog] 로그인 이력 저장 실패: userId={}", userId, e);
        }
    }

    /**
     * 로그인 이력 조회
     */
    public List<UserLoginHistVO> getLoginHistory(String userId, int limit) {
        return securityLogMapper.selectLoginHistByUserId(userId, limit);
    }

    // ==================== 유틸리티 메서드 ====================

    /**
     * 클라이언트 IP 추출 (프록시 환경 고려)
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 여러 IP가 있는 경우 첫 번째 IP 사용
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
