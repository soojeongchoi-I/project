package com.lgsh.global.security.jwt;

import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import com.lgsh.global.security.domain.CustomUserDetails;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * [Global Security JWT]
 * JWT 토큰 생성, 파싱, 검증을 담당하는 유틸리티 컴포넌트입니다.
 */
@Getter
@Slf4j
@Component
public class JwtProvider {

    private static final String AUTHORITIES_KEY = "auth";
    private static final String COMPANY_KEY = "company";

    @Value("${jwt.secret}")
    private String secretKeyPlain;

    @Value("${jwt.expiration}")
    private long accessTokenValidityInMilliseconds;

    @Value("${jwt.refresh-expiration}")
    private long refreshTokenValidityInMilliseconds;

    private SecretKey key;

    /**
     * 의존성 주입 후 비밀키를 SecretKey 객체로 초기화합니다.
     */
    @PostConstruct
    public void init() {
    	byte[] keyBytes = Decoders.BASE64.decode(secretKeyPlain);
    	this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * [Access Token 생성]
     * 사용자의 ID, 권한, 소속 원청사 정보를 담아 토큰을 만듭니다.
     */
    public String createAccessToken(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        
        String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        long now = (new Date()).getTime();
        Date validity = new Date(now + this.accessTokenValidityInMilliseconds);

        return Jwts.builder()
                .subject(userDetails.getUserId())         // sub: 사용자 ID
                .claim(AUTHORITIES_KEY, authorities)       // auth: ROLE_ADMIN 등
                .claim(COMPANY_KEY, userDetails.getCompanyId()) // company: 소속 원청사
                .issuedAt(new Date())                      // iat: 발행 시간
                .expiration(validity)                      // exp: 만료 시간
                .signWith(key)                             // 서명
                .compact();
    }

    /**
     * [Refresh Token 생성]
     * 별도의 정보 없이 만료 시간만 길게 설정하여 생성합니다.
     */
    public String createRefreshToken(String userId) {
        long now = (new Date()).getTime();
        Date validity = new Date(now + this.refreshTokenValidityInMilliseconds);

        return Jwts.builder()
                .subject(userId)
                .issuedAt(new Date())
                .expiration(validity)
                .signWith(key)
                .compact();
    }
    /**
     * [인증 정보 조회]
     * 토큰에 담긴 정보를 꺼내어 Spring Security의 Authentication 객체를 생성합니다.
     */
    public Authentication getAuthentication(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Collection<? extends GrantedAuthority> authorities =
                Arrays.stream(claims.get(AUTHORITIES_KEY).toString().split(","))
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

        // CustomUserDetails를 재구성하여 Authentication에 담습니다.
        CustomUserDetails principal = CustomUserDetails.builder()
                .userId(claims.getSubject())
                .role(claims.get(AUTHORITIES_KEY).toString().replace("ROLE_", ""))
                .companyId(claims.get(COMPANY_KEY).toString())
                .build();

        return new UsernamePasswordAuthenticationToken(principal, token, authorities);
    }
    /**
     * 토큰에서 사용자 ID(Subject)만 추출
     */
    public String getUserId(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    
    // 토큰 정보 추출 영역 (Extract / Parse)
    public long getExpiration(String token) {
        return Jwts.parser()
                .verifyWith(key)  // 서명 키 설정 (setSigningKey 대신 사용)
                .build()
                .parseSignedClaims(token) // (parseClaimsJws 대신 사용)
                .getPayload()     // (getBody 대신 사용)
                .getExpiration()
                .getTime();
    }


    
    /**
     * [토큰 유효성 검증]
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.security.SecurityException | MalformedJwtException e) {
            log.info("잘못된 JWT 서명입니다.");
        } catch (ExpiredJwtException e) {
            log.info("만료된 JWT 토큰입니다.");
        } catch (UnsupportedJwtException e) {
            log.info("지원되지 않는 JWT 토큰입니다.");
        } catch (IllegalArgumentException e) {
            log.info("JWT 토큰이 잘못되었습니다.");
        }
        return false;
    }
}