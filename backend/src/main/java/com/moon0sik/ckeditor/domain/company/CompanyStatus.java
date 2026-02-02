package com.moon0sik.ckeditor.domain.company;

/**
 * 회사 상태
 */
public enum CompanyStatus {
    /** 가입 대기 (이메일 인증 전) */
    PENDING,

    /** 활성 */
    ACTIVE,

    /** 정지 */
    SUSPENDED
}
