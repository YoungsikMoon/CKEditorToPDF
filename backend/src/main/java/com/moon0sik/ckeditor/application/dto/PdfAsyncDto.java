package com.moon0sik.ckeditor.application.dto;

import com.moon0sik.ckeditor.domain.pdf.PdfJobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * PDF 비동기 생성 요청/응답 DTO
 */
public class PdfAsyncDto {

    /**
     * PDF 생성 요청 (비동기)
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        private String htmlContent;
        private String pageSize;
        private String orientation;
        private Integer marginTop;
        private Integer marginBottom;
        private Integer marginLeft;
        private Integer marginRight;
        private Boolean printBackground;
    }

    /**
     * 작업 생성 응답
     */
    @Getter
    @AllArgsConstructor
    @Builder
    public static class JobResponse {
        private String jobId;
        private PdfJobStatus status;
        private String message;
        private LocalDateTime createdAt;
        private Integer queuePosition;
    }

    /**
     * 작업 상태 응답
     */
    @Getter
    @AllArgsConstructor
    @Builder
    public static class StatusResponse {
        private String jobId;
        private PdfJobStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime completedAt;
        private String errorMessage;
        private Long fileSizeBytes;
    }

    /**
     * 큐 상태 응답
     */
    @Getter
    @AllArgsConstructor
    @Builder
    public static class QueueStatusResponse {
        private int pendingJobs;
        private int totalJobs;
        private int workerCount;
    }
}
