package com.moon0sik.ckeditor.global.security;

/**
 * 테넌트 보안 컨텍스트
 * - ThreadLocal 기반 테넌트 정보 저장
 * - JWT 필터에서 설정, 요청 종료 후 clear
 */
public class TenantSecurityContext {

    private static final ThreadLocal<Long> COMPANY_SEQ = new ThreadLocal<>();
    private static final ThreadLocal<Long> USER_SEQ = new ThreadLocal<>();

    public static void setCompanySeq(Long companySeq) {
        COMPANY_SEQ.set(companySeq);
    }

    public static Long getCompanySeq() {
        return COMPANY_SEQ.get();
    }

    public static void setUserSeq(Long userSeq) {
        USER_SEQ.set(userSeq);
    }

    public static Long getUserSeq() {
        return USER_SEQ.get();
    }

    /**
     * 요청 종료 시 반드시 호출하여 메모리 누수 방지
     */
    public static void clear() {
        COMPANY_SEQ.remove();
        USER_SEQ.remove();
    }
}
