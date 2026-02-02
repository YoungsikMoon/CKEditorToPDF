package com.moon0sik.ckeditor.infrastructure.ratelimit;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate Limiting 필터
 * - IP당 요청 제한
 * - PDF API 과부하 방지
 */
@Slf4j
@Component
@Order(1)
public class RateLimitFilter implements Filter {

    // IP별 요청 카운트
    private final Map<String, RateLimitBucket> buckets = new ConcurrentHashMap<>();

    // 설정: 분당 최대 요청 수
    private static final int PDF_MAX_REQUESTS_PER_MINUTE = 10;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();
        String clientIp = getClientIp(httpRequest);

        // PDF API에만 적용
        if (path.startsWith("/api/pdf")) {
            RateLimitBucket bucket = buckets.computeIfAbsent(clientIp, k -> new RateLimitBucket());

            if (!bucket.tryConsume(PDF_MAX_REQUESTS_PER_MINUTE)) {
                log.warn("Rate limit exceeded for IP: {} on path: {}", clientIp, path);
                httpResponse.setStatus(429);
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write(
                        "{\"error\":\"Too many requests. Please try again later.\",\"code\":\"RATE_LIMIT_EXCEEDED\"}");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }

    /**
     * 간단한 Token Bucket 구현
     */
    private static class RateLimitBucket {
        private final AtomicInteger tokens;
        private long lastRefill;
        private static final long REFILL_INTERVAL_MS = 60000; // 1분

        public RateLimitBucket() {
            this.tokens = new AtomicInteger(30);
            this.lastRefill = System.currentTimeMillis();
        }

        public synchronized boolean tryConsume(int limit) {
            refillIfNeeded(limit);

            if (tokens.get() > 0) {
                tokens.decrementAndGet();
                return true;
            }
            return false;
        }

        private void refillIfNeeded(int limit) {
            long now = System.currentTimeMillis();
            if (now - lastRefill >= REFILL_INTERVAL_MS) {
                tokens.set(limit);
                lastRefill = now;
            }
        }
    }
}
