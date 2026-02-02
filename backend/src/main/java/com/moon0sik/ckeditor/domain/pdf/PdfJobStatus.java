package com.moon0sik.ckeditor.domain.pdf;

/**
 * PDF 작업 상태
 */
public enum PdfJobStatus {
    PENDING, // 대기 중
    PROCESSING, // 처리 중
    COMPLETED, // 완료
    FAILED // 실패
}
