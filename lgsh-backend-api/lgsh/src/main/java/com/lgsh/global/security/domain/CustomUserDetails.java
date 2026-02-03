package com.lgsh.global.security.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * [Global Security Domain]
 * 스프링 시큐리티의 Authentication 객체에 저장될 커스텀 사용자 상세 정보입니다.
 */
@Getter
@ToString(exclude = "password") // 보안상 비밀번호는 로그 출력에서 제외
public class CustomUserDetails implements UserDetails {

    // --- [시스템 식별 정보] ---
    private final String userId;      // TB_USER.USER_ID (PK)
    private final String companyId;   // TB_USER.COMPANY_ID (데이터 격리용)
    private final String role;        // TB_USER.ROLE_ID
    
    // --- [인증 및 부가 정보] ---
    private final String password;    // 암호화된 비밀번호
    private final String name;        // 사용자 실명 (USER_NM)
    private final String email;       // 이메일
    
    // --- [계정 상태 정보] ---
    private final boolean isEnabled;
    private final boolean isAccountNonLocked;
    private final boolean isAccountNonExpired;
    private final boolean isCredentialsNonExpired;

    @Builder
    public CustomUserDetails(String userId, String companyId, String role, String password, 
                             String username, String email, boolean isEnabled, 
                             boolean isAccountNonLocked, boolean isAccountNonExpired, 
                             boolean isCredentialsNonExpired) {
        this.userId = userId;
        this.companyId = companyId;
        this.role = role;
        this.password = password;
        this.name = username; // UserVO의 userNm을 저장
        this.email = email;
        this.isEnabled = isEnabled;
        this.isAccountNonLocked = isAccountNonLocked;
        this.isAccountNonExpired = isAccountNonExpired;
        this.isCredentialsNonExpired = isCredentialsNonExpired;
    }

    /**
     * 권한(Role) 반환
     * 시큐리티 표준 규격에 따라 "ROLE_" 접두사를 부여합니다.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role));
    }

    /**
     * 시큐리티의 고유 식별자(Username)로 우리 시스템의 PK인 userId를 반환하게 합니다.
     * 이 설정 덕분에 로그인 이후 시큐리티 컨텍스트에서 ID 기반 식별이 용이해집니다.
     */
    @Override
    public String getUsername() {
        return userId;
    }

    @Override
    public String getPassword() {
        return password;
    }

    // --- [계정 상태 체크 메서드 구현] ---
    @Override
    public boolean isAccountNonExpired() { return isAccountNonExpired; }

    @Override
    public boolean isAccountNonLocked() { return isAccountNonLocked; }

    @Override
    public boolean isCredentialsNonExpired() { return isCredentialsNonExpired; }

    @Override
    public boolean isEnabled() { return isEnabled; }
}