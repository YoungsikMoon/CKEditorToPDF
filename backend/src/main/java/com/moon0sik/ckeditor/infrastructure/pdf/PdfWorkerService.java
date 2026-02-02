package com.moon0sik.ckeditor.infrastructure.pdf;

import com.moon0sik.ckeditor.domain.pdf.PdfGenerator;
import com.moon0sik.ckeditor.domain.pdf.PdfJob;
import com.moon0sik.ckeditor.infrastructure.cache.PdfCacheService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * PDF 워커 서비스
 * - 백그라운드에서 PDF 작업 처리
 * - 워커 풀로 병렬 처리
 * - 캐싱 통합
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PdfWorkerService {

    private final PdfJobQueue jobQueue;
    private final PdfGenerator pdfGenerator;
    private final PdfCacheService cacheService;

    // 워커 설정
    private static final int WORKER_COUNT = 5;
    private ExecutorService workerPool;
    private final AtomicBoolean running = new AtomicBoolean(true);

    // 통계
    private final AtomicLong totalProcessed = new AtomicLong(0);
    private final AtomicLong totalCacheHits = new AtomicLong(0);
    private final AtomicLong totalProcessingTimeMs = new AtomicLong(0);

    @PostConstruct
    public void init() {
        workerPool = Executors.newFixedThreadPool(WORKER_COUNT);

        // 워커 스레드 시작
        for (int i = 0; i < WORKER_COUNT; i++) {
            final int workerId = i;
            workerPool.submit(() -> workerLoop(workerId));
        }

        log.info("PDF Worker Service started with {} workers", WORKER_COUNT);
    }

    @PreDestroy
    public void shutdown() {
        running.set(false);
        workerPool.shutdown();
        try {
            if (!workerPool.awaitTermination(30, TimeUnit.SECONDS)) {
                workerPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            workerPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("PDF Worker Service stopped");
    }

    /**
     * 워커 루프 - 큐에서 작업을 가져와 처리
     */
    private void workerLoop(int workerId) {
        log.info("Worker {} started", workerId);

        while (running.get()) {
            try {
                Optional<PdfJob> jobOpt = jobQueue.dequeue();

                if (jobOpt.isPresent()) {
                    processJob(jobOpt.get(), workerId);
                } else {
                    // 대기 작업 없으면 잠시 대기
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("Worker {} error: {}", workerId, e.getMessage(), e);
            }
        }

        log.info("Worker {} stopped", workerId);
    }

    /**
     * 작업 처리 (캐싱 적용)
     */
    private void processJob(PdfJob job, int workerId) {
        log.info("Worker {} processing job: {}", workerId, job.getJobId());

        try {
            job.markProcessing();

            String optionsHash = job.getOptions().hashCode() + "";

            // 캐시 확인
            Optional<byte[]> cached = cacheService.get(job.getHtmlContent(), optionsHash);

            if (cached.isPresent()) {
                // 캐시 히트
                job.markCompleted(cached.get());
                totalCacheHits.incrementAndGet();
                log.info("Worker {} cache hit for job: {}, size: {} bytes",
                        workerId, job.getJobId(), cached.get().length);
            } else {
                // 캐시 미스 - PDF 생성
                long start = System.currentTimeMillis();
                byte[] pdf = pdfGenerator.generate(job.getHtmlContent(), job.getOptions());
                long elapsed = System.currentTimeMillis() - start;

                // 캐시에 저장
                cacheService.put(job.getHtmlContent(), optionsHash, pdf);

                job.markCompleted(pdf);
                totalProcessingTimeMs.addAndGet(elapsed);
                log.info("Worker {} completed job: {} in {}ms, size: {} bytes",
                        workerId, job.getJobId(), elapsed, pdf.length);
            }

            totalProcessed.incrementAndGet();

        } catch (Exception e) {
            job.markFailed(e.getMessage());
            log.error("Worker {} failed job: {} - {}", workerId, job.getJobId(), e.getMessage());
        }
    }

    /**
     * 정기적 정리 (5분마다)
     */
    @Scheduled(fixedRate = 300000)
    public void scheduledCleanup() {
        jobQueue.cleanup();
    }

    /**
     * 상태 정보
     */
    public int getPendingCount() {
        return jobQueue.getPendingCount();
    }

    public int getTotalCount() {
        return jobQueue.getTotalCount();
    }

    public long getTotalProcessed() {
        return totalProcessed.get();
    }

    public long getTotalCacheHits() {
        return totalCacheHits.get();
    }

    public long getAverageProcessingTimeMs() {
        long processed = totalProcessed.get() - totalCacheHits.get();
        return processed > 0 ? totalProcessingTimeMs.get() / processed : 0;
    }
}
