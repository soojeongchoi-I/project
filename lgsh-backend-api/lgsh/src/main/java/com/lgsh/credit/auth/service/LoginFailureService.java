package com.lgsh.credit.auth.service;

import com.lgsh.credit.config.service.SysConfigService;
import com.lgsh.credit.user.mapper.UserMapper;
import com.lgsh.credit.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로그인 실패 처리 서비스
 * - 별도 트랜잭션(REQUIRES_NEW)으로 실패 횟수 증가 및 계정 잠금 처리
 * - 메인 트랜잭션이 롤백되어도 실패 횟수는 커밋됨
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginFailureService {

    private final UserMapper userMapper;
    private final SysConfigService sysConfigService;

    /**
     * 로그인 실패 처리: 실패 횟수 증가 및 최대 횟수 초과 시 계정 잠금
     * REQUIRES_NEW: 새로운 트랜잭션에서 실행되어 메인 트랜잭션 롤백과 무관하게 커밋됨
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleLoginFailure(String userId) {
        // 1. 실패 횟수 증가 (먼저 UPDATE)
        userMapper.incrementFailLoginCnt(userId);

        // 2. 증가된 후의 사용자 정보 조회 (정확한 실패 횟수 확인)
        UserVO user = userMapper.findByUserId(userId).orElse(null);
        if (user == null) {
            // 존재하지 않는 사용자의 경우 추가 처리 불필요
            return;
        }

        // 현재 실패 횟수 확인 (DB에서 증가된 값)
        int currentFailCnt = user.getFailLoginCnt() != null ? user.getFailLoginCnt() : 0;
        int maxFailCnt = sysConfigService.getMaxLoginFailCount();

        log.info("[Auth] 로그인 실패 횟수: {}/{} (userId: {})", currentFailCnt, maxFailCnt, userId);

        // 최대 실패 횟수 초과 시 계정 잠금
        if (currentFailCnt >= maxFailCnt) {
            userMapper.lockAccount(userId);
            log.warn("[Auth] 계정 잠금 처리됨 (실패 횟수 초과): {}", userId);
        }
    }
}
