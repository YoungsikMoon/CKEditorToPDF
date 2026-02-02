package com.moon0sik.ckeditor.infrastructure.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT 토큰 Provider
 * - Access Token, Refresh Token 생성
 * - 토큰 검증 및 Claims 추출
 */
@Component
@Slf4j
public class JwtTokenProvider {

    @Value("${jwt.secret:your-256-bit-secret-key-here-minimum-32-chars}")
    private String secretKey;

    @Getter
    @Value("${jwt.access-token-expiration:900000}")
    private long accessTokenExpiration; // 15분

    @Value("${jwt.refresh-token-expiration:604800000}")
    private long refreshTokenExpiration; // 7일

    private SecretKey key;

    @PostConstruct
    public void init() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Access Token 생성
     */
    public String createAccessToken(CustomUserDetails user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenExpiration);

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("companySeq", user.getCompanySeq())
                .claim("userSeq", user.getId())
                .claim("name", user.getName())
                .claim("roles", user.getRoles())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /**
     * Refresh Token 생성
     */
    public String createRefreshToken(String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshTokenExpiration);

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /**
     * 토큰 검증
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 토큰에서 Claims 추출
     */
    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 토큰에서 이메일 추출
     */
    public String getEmail(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * 토큰에서 companySeq 추출
     */
    public Long getCompanySeq(String token) {
        return getClaims(token).get("companySeq", Long.class);
    }

    /**
     * 토큰에서 userSeq 추출
     */
    public Long getUserSeq(String token) {
        return getClaims(token).get("userSeq", Long.class);
    }
}
