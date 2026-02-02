package com.moon0sik.ckeditor.application.dto;

/**
 * PDF 생성 요청 DTO
 */
public record PdfGenerationRequest(
        String pageSize, // A4, Letter, Legal
        String orientation, // portrait, landscape
        Integer marginTop,
        Integer marginBottom,
        Integer marginLeft,
        Integer marginRight) {
    public static PdfGenerationRequest defaultRequest() {
        return new PdfGenerationRequest("A4", "portrait", 20, 20, 15, 15);
    }
}
