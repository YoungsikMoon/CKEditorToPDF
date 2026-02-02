package com.moon0sik.ckeditor.domain.pdf;

/**
 * PDF 생성기 인터페이스 (Domain Layer)
 * - 인프라 의존성 없이 순수 도메인 계약 정의
 * - DIP (Dependency Inversion Principle) 적용
 */
public interface PdfGenerator {

    /**
     * HTML 컨텐츠를 PDF로 변환
     * 
     * @param htmlContent HTML 컨텐츠
     * @param options     PDF 생성 옵션
     * @return PDF 바이트 배열
     */
    byte[] generate(String htmlContent, PdfOptions options);

    /**
     * PDF 생성 지원 여부 확인
     */
    boolean isAvailable();
}
