package com.moon0sik.ckeditor.infrastructure.security;

import com.moon0sik.ckeditor.global.security.TenantSecurityContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.lang.NonNull;

import java.io.IOException;

/**
 * JWT 인증 필터
 * - Authorization 헤더에서 Bearer 토큰 추출
 * - 토큰 검증 후 SecurityContext 설정
 * - 테넌트 컨텍스트 설정
 */
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String token = resolveToken(request);

        if (token != null && jwtTokenProvider.validateToken(token)) {
            Claims claims = jwtTokenProvider.getClaims(token);

            // 사용자 정보 생성
            CustomUserDetails userDetails = CustomUserDetails.from(claims);

            // SecurityContext에 설정
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 테넌트 컨텍스트 설정
            TenantSecurityContext.setCompanySeq(userDetails.getCompanySeq());
            TenantSecurityContext.setUserSeq(userDetails.getId());

            log.debug("JWT 인증 성공: email={}, companySeq={}",
                    userDetails.getEmail(), userDetails.getCompanySeq());
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            // 요청 종료 후 반드시 clear (메모리 누수 방지)
            TenantSecurityContext.clear();
        }
    }

    /**
     * Authorization 헤더에서 Bearer 토큰 추출
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
