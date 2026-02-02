package com.moon0sik.ckeditor.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * JPA Auditing 설정
 * - regId, updId 자동 설정
 * - 워크플로우: backend-init.md 준수
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        // 포트폴리오용: 실제 운영 환경에서는 SecurityContextHolder에서 사용자 ID 추출
        return () -> Optional.ofNullable("SYSTEM");
    }
}
