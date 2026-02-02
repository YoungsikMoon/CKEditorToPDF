package com.moon0sik.ckeditor.domain.pdf;

import lombok.Builder;
import lombok.Getter;

/**
 * PDF 생성 옵션 (Domain Layer)
 * - Value Object 패턴
 */
@Getter
@Builder
public class PdfOptions {

    @Builder.Default
    private String pageSize = "A4";

    @Builder.Default
    private String orientation = "portrait"; // portrait, landscape

    @Builder.Default
    private int marginTop = 20;

    @Builder.Default
    private int marginBottom = 20;

    @Builder.Default
    private int marginLeft = 15;

    @Builder.Default
    private int marginRight = 15;

    @Builder.Default
    private boolean printBackground = true;

    @Builder.Default
    private String headerTemplate = "";

    @Builder.Default
    private String footerTemplate = "";

    @Builder.Default
    private boolean displayHeaderFooter = false;

    public static PdfOptions defaultOptions() {
        return PdfOptions.builder().build();
    }
}
