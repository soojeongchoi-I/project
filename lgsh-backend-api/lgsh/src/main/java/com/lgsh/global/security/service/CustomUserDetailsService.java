package com.lgsh.global.security.service;

import com.lgsh.credit.user.mapper.UserMapper;
import com.lgsh.credit.user.vo.UserVO;
import com.lgsh.global.security.domain.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * [Global Security Service]
 * Spring Security의 인증 과정에서 DB로부터 사용자 정보를 조회하는 인터페이스 구현체입니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    /**
     * 사용자가 입력한 ID(userId)를 기반으로 인증 정보를 로드합니다.
     * @param userId 로그인 시 입력한 아이디
     * @return 스프링 시큐리티가 인지할 수 있는 UserDetails 구현체
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        log.debug("[Security] 로그인 시도 ID: {}", userId);

        // 1. 도메인 영역의 Mapper를 통해 DB 사용자 조회
        UserVO userVO = userMapper.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("[Security] 사용자를 찾을 수 없음: {}", userId);
                    return new UsernameNotFoundException("존재하지 않는 사용자 ID입니다: " + userId);
                });

        // 2. 계정 상태값 확인 (Y/N -> boolean)
        boolean isEnabled = "Y".equals(userVO.getUseYn());
        boolean isNonLocked = "N".equals(userVO.getAccountLockYn());

        // 3. 보안 도메인 객체(CustomUserDetails)로 변환하여 반환
        return CustomUserDetails.builder()
                .userId(userVO.getUserId())
                .password(userVO.getUserPwd())
                .role(userVO.getRoleId())
                .username(userVO.getUserNm())    // UserDetails.getUsername() 용도가 아닌 실제 성명 저장용
                .email(userVO.getEmail())
                .companyId(userVO.getCompanyId())
                .isEnabled(isEnabled)
                .isAccountNonLocked(isNonLocked)
                .isAccountNonExpired(true)
                .isCredentialsNonExpired(true)
                .build();
    }
}