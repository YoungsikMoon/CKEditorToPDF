package com.moon0sik.ckeditor.infrastructure.pdf;

import com.moon0sik.ckeditor.domain.pdf.PdfJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * 인메모리 PDF 작업 큐
 * - 대기 작업 관리
 * - 완료 작업 임시 저장 (다운로드용)
 */
@Slf4j
@Component
public class PdfJobQueue {

    // 대기 중인 작업
    private final ConcurrentLinkedQueue<PdfJob> pendingQueue = new ConcurrentLinkedQueue<>();

    // 모든 작업 (상태 조회용)
    private final Map<String, PdfJob> jobStore = new ConcurrentHashMap<>();

    // 최대 저장 개수 (메모리 관리)
    private static final int MAX_COMPLETED_JOBS = 1000;

    /**
     * 작업 추가
     */
    public void enqueue(PdfJob job) {
        jobStore.put(job.getJobId(), job);
        pendingQueue.offer(job);
        log.info("PDF job enqueued: {}, queue size: {}", job.getJobId(), pendingQueue.size());
    }

    /**
     * 대기 작업 가져오기 (FIFO)
     */
    public Optional<PdfJob> dequeue() {
        PdfJob job = pendingQueue.poll();
        return Optional.ofNullable(job);
    }

    /**
     * 작업 조회
     */
    public Optional<PdfJob> findById(String jobId) {
        return Optional.ofNullable(jobStore.get(jobId));
    }

    /**
     * 작업 삭제 (다운로드 후 정리)
     */
    public void remove(String jobId) {
        jobStore.remove(jobId);
    }

    /**
     * 대기 작업 수
     */
    public int getPendingCount() {
        return pendingQueue.size();
    }

    /**
     * 전체 작업 수
     */
    public int getTotalCount() {
        return jobStore.size();
    }

    /**
     * 오래된 완료 작업 정리 (메모리 관리)
     */
    public void cleanup() {
        if (jobStore.size() > MAX_COMPLETED_JOBS) {
            int removeCount = jobStore.size() - MAX_COMPLETED_JOBS;
            jobStore.entrySet().stream()
                    .filter(e -> e.getValue().isCompleted() || e.getValue().isFailed())
                    .limit(removeCount)
                    .map(Map.Entry::getKey)
                    .toList()
                    .forEach(jobStore::remove);
            log.info("Cleaned up {} old jobs", removeCount);
        }
    }
}
