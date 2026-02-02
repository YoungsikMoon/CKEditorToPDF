package com.moon0sik.ckeditor.global.aop;

/**
 * 현재 스레드의 테넌트 정보를 저장하는 ThreadLocal 컨텍스트
 * - 워크플로우: backend-init.md 준수
 */
public class TenantContext {

    private static final ThreadLocal<Long> CURRENT_TENANT = new ThreadLocal<>();

    public static void setCurrentTenant(Long companySeq) {
        CURRENT_TENANT.set(companySeq);
    }

    public static Long getCurrentTenant() {
        return CURRENT_TENANT.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
