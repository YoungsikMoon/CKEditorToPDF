package com.moon0sik.ckeditor.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 에러 코드 정의
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON-001", "서버 내부 오류가 발생했습니다"),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON-002", "입력값이 올바르지 않습니다"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMON-003", "리소스를 찾을 수 없습니다"),

    // 인증
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "AUTH-001", "이메일 또는 비밀번호가 올바르지 않습니다"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH-002", "유효하지 않은 토큰입니다"),
    EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH-003", "만료된 토큰입니다"),
    ACCOUNT_LOCKED(HttpStatus.FORBIDDEN, "AUTH-004", "계정이 잠겼습니다. 관리자에게 문의하세요"),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "AUTH-005", "접근 권한이 없습니다"),

    // 회사
    COMPANY_NOT_FOUND(HttpStatus.NOT_FOUND, "COMPANY-001", "회사를 찾을 수 없습니다"),
    DUPLICATE_BUSINESS_NUMBER(HttpStatus.CONFLICT, "COMPANY-002", "이미 등록된 사업자번호입니다"),

    // 사용자
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER-001", "사용자를 찾을 수 없습니다"),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "USER-002", "이미 등록된 이메일입니다"),

    // 게시글
    ARTICLE_NOT_FOUND(HttpStatus.NOT_FOUND, "ARTICLE-001", "게시글을 찾을 수 없습니다"),

    // PDF
    PDF_GENERATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "PDF-001", "PDF 생성에 실패했습니다");

    private final HttpStatus status;
    private final String code;
    private final String message;
}
