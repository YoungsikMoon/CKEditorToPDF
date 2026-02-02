package com.moon0sik.ckeditor.interfaces.rest;

import com.moon0sik.ckeditor.application.ArticleApplicationService;
import com.moon0sik.ckeditor.application.PdfGenerationService;
import com.moon0sik.ckeditor.application.dto.ArticleResponse;
import com.moon0sik.ckeditor.application.dto.CreateArticleRequest;
import com.moon0sik.ckeditor.application.dto.PdfGenerationRequest;
import com.moon0sik.ckeditor.domain.article.ArticleStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * ArticleController (Interfaces Layer)
 * - REST API 엔드포인트 정의
 * - 요청 유효성 검증
 * - 응답 생성
 */
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Tag(name = "Article", description = "게시글 API")
public class ArticleController {

    private final ArticleApplicationService articleService;
    private final PdfGenerationService pdfGenerationService;

    @PostMapping
    @Operation(summary = "게시글 생성")
    public ResponseEntity<ArticleResponse> createArticle(
            @RequestHeader(value = "X-Company-Seq", required = false, defaultValue = "1") Long companySeq,
            @RequestHeader(value = "X-User-Seq", required = false, defaultValue = "1") Long userSeq,
            @Valid @RequestBody CreateArticleRequest request) {

        ArticleResponse response = articleService.createArticle(companySeq, userSeq, request);
        URI location = java.util.Objects.requireNonNull(URI.create("/api/articles/" + response.id()));
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "게시글 단건 조회")
    public ResponseEntity<ArticleResponse> getArticle(@PathVariable Long id) {
        ArticleResponse response = articleService.getArticle(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "게시글 목록 조회 (Keyset Pagination)")
    public ResponseEntity<List<ArticleResponse>> getArticles(
            @RequestHeader(value = "X-Company-Seq", required = false, defaultValue = "1") Long companySeq,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "20") int size) {

        List<ArticleResponse> responses = articleService.getArticles(companySeq, cursor, size);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "상태별 게시글 조회")
    public ResponseEntity<List<ArticleResponse>> getArticlesByStatus(
            @RequestHeader(value = "X-Company-Seq", required = false, defaultValue = "1") Long companySeq,
            @PathVariable ArticleStatus status,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "20") int size) {

        List<ArticleResponse> responses = articleService.getArticlesByStatus(companySeq, status, cursor, size);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    @Operation(summary = "게시글 수정")
    public ResponseEntity<ArticleResponse> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody CreateArticleRequest request) {

        ArticleResponse response = articleService.updateArticle(id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "게시글 발행")
    public ResponseEntity<ArticleResponse> publishArticle(@PathVariable Long id) {
        ArticleResponse response = articleService.publishArticle(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "게시글 삭제")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "게시글 검색")
    public ResponseEntity<List<ArticleResponse>> searchArticles(
            @RequestHeader(value = "X-Company-Seq", required = false, defaultValue = "1") Long companySeq,
            @RequestParam String keyword,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "20") int size) {

        List<ArticleResponse> responses = articleService.searchArticles(companySeq, keyword, cursor, size);
        return ResponseEntity.ok(responses);
    }

    // ==================== PDF 관련 엔드포인트 ====================

    @GetMapping("/{id}/pdf")
    @Operation(summary = "게시글 PDF 다운로드")
    public ResponseEntity<byte[]> downloadPdf(
            @PathVariable Long id,
            @RequestParam(defaultValue = "A4") String pageSize,
            @RequestParam(defaultValue = "portrait") String orientation) {

        PdfGenerationRequest request = new PdfGenerationRequest(
                pageSize, orientation, 20, 20, 15, 15);

        byte[] pdf = pdfGenerationService.generatePdfFromArticle(id, request);

        ArticleResponse article = articleService.getArticle(id);
        String filename = article.title() + ".pdf";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(filename, StandardCharsets.UTF_8)
                        .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }

    @GetMapping("/pdf/status")
    @Operation(summary = "PDF 생성 서비스 상태 확인")
    public ResponseEntity<Map<String, Object>> getPdfStatus() {
        return ResponseEntity.ok(Map.of(
                "available", pdfGenerationService.isAvailable(),
                "engine", "Playwright (Chromium)"));
    }

    @PostMapping("/preview-pdf")
    @Operation(summary = "HTML에서 PDF 미리보기 생성", description = "저장되지 않은 HTML 콘텐츠를 PDF로 변환")
    public ResponseEntity<byte[]> previewPdf(
            @RequestBody Map<String, String> request) {

        String htmlContent = request.get("htmlContent");
        String title = request.getOrDefault("title", "미리보기");

        if (htmlContent == null || htmlContent.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        PdfGenerationRequest pdfRequest = new PdfGenerationRequest(
                "A4", "portrait", 20, 20, 15, 15);

        byte[] pdf = pdfGenerationService.generatePdfFromHtml(htmlContent, title, pdfRequest);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.inline()
                        .filename(title + ".pdf", StandardCharsets.UTF_8)
                        .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}
