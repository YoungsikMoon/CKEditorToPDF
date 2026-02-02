package com.moon0sik.ckeditor.domain.pdf;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PDF 생성 작업 도메인 객체
 */
@Getter
@Builder
public class PdfJob {

    private final String jobId;
    private final String htmlContent;
    private final PdfOptions options;
    private final Long userId;
    private final Long companySeq;
    private final LocalDateTime createdAt;

    private PdfJobStatus status;
    private byte[] result;
    private String errorMessage;
    private LocalDateTime completedAt;

    public static PdfJob create(String htmlContent, PdfOptions options, Long userId, Long companySeq) {
        return PdfJob.builder()
                .jobId(UUID.randomUUID().toString())
                .htmlContent(htmlContent)
                .options(options)
                .userId(userId)
                .companySeq(companySeq)
                .createdAt(LocalDateTime.now())
                .status(PdfJobStatus.PENDING)
                .build();
    }

    public void markProcessing() {
        this.status = PdfJobStatus.PROCESSING;
    }

    public void markCompleted(byte[] result) {
        this.status = PdfJobStatus.COMPLETED;
        this.result = result;
        this.completedAt = LocalDateTime.now();
    }

    public void markFailed(String errorMessage) {
        this.status = PdfJobStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }

    public boolean isCompleted() {
        return this.status == PdfJobStatus.COMPLETED;
    }

    public boolean isFailed() {
        return this.status == PdfJobStatus.FAILED;
    }
}
