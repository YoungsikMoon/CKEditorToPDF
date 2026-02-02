package com.moon0sik.ckeditor.interfaces.rest;

import com.moon0sik.ckeditor.application.dto.PdfAsyncDto.*;
import com.moon0sik.ckeditor.domain.pdf.PdfJob;
import com.moon0sik.ckeditor.domain.pdf.PdfJobStatus;
import com.moon0sik.ckeditor.domain.pdf.PdfOptions;
import com.moon0sik.ckeditor.infrastructure.pdf.PdfJobQueue;
import com.moon0sik.ckeditor.infrastructure.pdf.PdfWorkerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * PDF 비동기 생성 API
 * - 대규모 사용자 대응
 * - 작업 큐 기반 비동기 처리
 */
@Slf4j
@RestController
@RequestMapping("/api/pdf")
@RequiredArgsConstructor
@Tag(name = "PDF", description = "PDF 비동기 생성 API")
public class PdfAsyncController {

    private final PdfJobQueue jobQueue;
    private final PdfWorkerService workerService;

    /**
     * PDF 생성 요청 (비동기)
     * - 즉시 jobId 반환
     * - 백그라운드에서 처리
     */
    @PostMapping("/generate")
    @Operation(summary = "PDF 생성 요청", description = "비동기로 PDF 생성을 요청합니다. jobId를 반환합니다.")
    public ResponseEntity<JobResponse> requestGeneration(@RequestBody CreateRequest request) {

        // PdfOptions 생성
        PdfOptions options = PdfOptions.builder()
                .pageSize(request.getPageSize() != null ? request.getPageSize() : "A4")
                .orientation(request.getOrientation() != null ? request.getOrientation() : "portrait")
                .marginTop(request.getMarginTop() != null ? request.getMarginTop() : 20)
                .marginBottom(request.getMarginBottom() != null ? request.getMarginBottom() : 20)
                .marginLeft(request.getMarginLeft() != null ? request.getMarginLeft() : 15)
                .marginRight(request.getMarginRight() != null ? request.getMarginRight() : 15)
                .printBackground(request.getPrintBackground() != null ? request.getPrintBackground() : true)
                .build();

        // 작업 생성 및 큐에 추가
        PdfJob job = PdfJob.create(request.getHtmlContent(), options, null, null);
        jobQueue.enqueue(job);

        log.info("PDF generation requested: {}", job.getJobId());

        return ResponseEntity.accepted().body(JobResponse.builder()
                .jobId(job.getJobId())
                .status(job.getStatus())
                .message("PDF 생성 요청이 접수되었습니다.")
                .createdAt(job.getCreatedAt())
                .queuePosition(jobQueue.getPendingCount())
                .build());
    }

    /**
     * 작업 상태 조회
     */
    @GetMapping("/status/{jobId}")
    @Operation(summary = "작업 상태 조회", description = "PDF 생성 작업의 현재 상태를 조회합니다.")
    public ResponseEntity<StatusResponse> getStatus(@PathVariable String jobId) {

        Optional<PdfJob> jobOpt = jobQueue.findById(jobId);

        if (jobOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        PdfJob job = jobOpt.get();

        return ResponseEntity.ok(StatusResponse.builder()
                .jobId(job.getJobId())
                .status(job.getStatus())
                .createdAt(job.getCreatedAt())
                .completedAt(job.getCompletedAt())
                .errorMessage(job.getErrorMessage())
                .fileSizeBytes(job.getResult() != null ? (long) job.getResult().length : null)
                .build());
    }

    /**
     * PDF 다운로드
     */
    @GetMapping("/download/{jobId}")
    @Operation(summary = "PDF 다운로드", description = "생성 완료된 PDF를 다운로드합니다.")
    public ResponseEntity<byte[]> download(@PathVariable String jobId) {

        Optional<PdfJob> jobOpt = jobQueue.findById(jobId);

        if (jobOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        PdfJob job = jobOpt.get();

        if (job.getStatus() != PdfJobStatus.COMPLETED) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(null);
        }

        byte[] pdf = job.getResult();

        // 다운로드 후 작업 정리
        jobQueue.remove(jobId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("document_" + jobId.substring(0, 8) + ".pdf")
                .build());
        headers.setContentLength(pdf.length);

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    /**
     * 큐 상태 조회
     */
    @GetMapping("/queue/status")
    @Operation(summary = "큐 상태", description = "현재 대기 중인 작업 수를 조회합니다.")
    public ResponseEntity<QueueStatusResponse> getQueueStatus() {
        return ResponseEntity.ok(QueueStatusResponse.builder()
                .pendingJobs(workerService.getPendingCount())
                .totalJobs(workerService.getTotalCount())
                .workerCount(5)
                .build());
    }

    /**
     * 통계 정보 조회
     */
    @GetMapping("/stats")
    @Operation(summary = "통계 조회", description = "PDF 생성 통계를 조회합니다.")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(java.util.Map.of(
                "totalProcessed", workerService.getTotalProcessed(),
                "cacheHits", workerService.getTotalCacheHits(),
                "cacheHitRate", workerService.getTotalProcessed() > 0
                        ? (double) workerService.getTotalCacheHits() / workerService.getTotalProcessed()
                        : 0,
                "avgProcessingTimeMs", workerService.getAverageProcessingTimeMs(),
                "pendingJobs", workerService.getPendingCount()));
    }
}
