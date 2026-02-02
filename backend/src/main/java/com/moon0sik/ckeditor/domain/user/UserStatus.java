package com.moon0sik.ckeditor.domain.user;

/**
 * 사용자 상태
 */
public enum UserStatus {
    /** 가입 대기 */
    PENDING,

    /** 활성 */
    ACTIVE,

    /** 잠금 (로그인 5회 실패 등) */
    LOCKED
}
