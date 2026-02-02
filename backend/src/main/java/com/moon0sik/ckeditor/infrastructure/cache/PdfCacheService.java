package com.moon0sik.ckeditor.infrastructure.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * PDF 캐시 서비스
 * - 동일 HTML 컨텐츠에 대한 PDF 캐싱
 * - 중복 생성 방지
 */
@Slf4j
@Service
public class PdfCacheService {

    // Caffeine 캐시: 최대 100개, 1시간 TTL
    private final Cache<String, byte[]> cache = Caffeine.newBuilder()
            .maximumSize(100)
            .expireAfterWrite(1, TimeUnit.HOURS)
            .recordStats()
            .build();

    /**
     * 캐시에서 PDF 조회
     */
    public Optional<byte[]> get(String htmlContent, String optionsHash) {
        String key = generateKey(htmlContent, optionsHash);
        byte[] cached = cache.getIfPresent(key);

        if (cached != null) {
            log.info("Cache HIT for key: {}", key.substring(0, 16));
            return Optional.of(cached);
        }

        log.debug("Cache MISS for key: {}", key.substring(0, 16));
        return Optional.empty();
    }

    /**
     * PDF를 캐시에 저장
     */
    public void put(String htmlContent, String optionsHash, byte[] pdf) {
        String key = generateKey(htmlContent, optionsHash);
        cache.put(key, pdf);
        log.info("Cached PDF: key={}, size={} bytes", key.substring(0, 16), pdf.length);
    }

    /**
     * 캐시 키 생성 (HTML + 옵션의 해시)
     */
    private String generateKey(String htmlContent, String optionsHash) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String combined = htmlContent + "|" + optionsHash;
            byte[] hash = digest.digest(combined.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256은 항상 사용 가능
            throw new RuntimeException(e);
        }
    }

    /**
     * 캐시 통계
     */
    public CacheStats getStats() {
        var stats = cache.stats();
        return new CacheStats(
                cache.estimatedSize(),
                stats.hitCount(),
                stats.missCount(),
                stats.hitRate());
    }

    /**
     * 캐시 전체 삭제
     */
    public void clear() {
        cache.invalidateAll();
        log.info("PDF cache cleared");
    }

    public record CacheStats(
            long size,
            long hitCount,
            long missCount,
            double hitRate) {
    }
}
