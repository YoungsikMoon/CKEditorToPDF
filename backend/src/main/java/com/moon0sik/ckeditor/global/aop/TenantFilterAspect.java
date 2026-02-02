package com.moon0sik.ckeditor.global.aop;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * TenantContext를 관리하는 AOP
 * - X-Company-Seq 헤더에서 테넌트 ID 추출
 * - ThreadLocal에 저장하여 서비스 레이어에서 사용
 * - 워크플로우: backend-init.md 준수
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class TenantFilterAspect {

    /**
     * Controller 레이어 진입 시 테넌트 컨텍스트 설정
     */
    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object setTenantContext(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder
                    .getRequestAttributes();

            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String companySeq = request.getHeader("X-Company-Seq");

                if (companySeq != null) {
                    TenantContext.setCurrentTenant(Long.valueOf(companySeq));
                    log.debug("Tenant context set: {}", companySeq);
                }
            }

            return joinPoint.proceed();
        } finally {
            TenantContext.clear();
        }
    }
}
