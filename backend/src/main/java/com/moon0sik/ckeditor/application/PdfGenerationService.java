package com.moon0sik.ckeditor.application;

import com.moon0sik.ckeditor.application.dto.PdfGenerationRequest;
import com.moon0sik.ckeditor.domain.article.Article;
import com.moon0sik.ckeditor.domain.article.ArticleRepository;
import com.moon0sik.ckeditor.domain.pdf.PdfGenerator;
import com.moon0sik.ckeditor.domain.pdf.PdfOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * PDF 생성 서비스 (Application Layer)
 * - 게시글을 PDF로 변환하는 유스케이스
 * - Content Hash 기반 캐싱 지원
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PdfGenerationService {

    private final ArticleRepository articleRepository;
    private final PdfGenerator pdfGenerator;

    /**
     * 게시글 ID로 PDF 생성
     */
    public byte[] generatePdfFromArticle(Long articleId, PdfGenerationRequest request) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다: " + articleId));

        log.info("Generating PDF for article: {} (contentHash: {})", articleId, article.getContentHash());

        // Phase 2: Content Hash 기반 캐싱
        // - 동일 contentHash는 Redis에서 캐시된 PDF 반환
        // - 현재는 매번 새로 생성

        PdfOptions options = buildOptions(request);
        String htmlContent = buildHtmlContent(article);

        return pdfGenerator.generate(htmlContent, options);
    }

    /**
     * HTML 컨텐츠 직접 변환
     */
    public byte[] generatePdfFromHtml(String htmlContent, PdfGenerationRequest request) {
        PdfOptions options = buildOptions(request);
        return pdfGenerator.generate(htmlContent, options);
    }

    /**
     * HTML 컨텐츠 직접 변환 (제목 포함)
     */
    public byte[] generatePdfFromHtml(String htmlContent, String title, PdfGenerationRequest request) {
        PdfOptions options = buildOptions(request);
        String fullHtml = buildHtmlWithTitle(htmlContent, title);
        return pdfGenerator.generate(fullHtml, options);
    }

    private String buildHtmlWithTitle(String htmlContent, String title) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(escapeHtml(title)).append("</h1>");
        html.append("<hr>");
        html.append("<div class=\"article-content\">").append(htmlContent).append("</div>");
        return html.toString();
    }

    /**
     * PDF 생성 가능 여부
     */
    public boolean isAvailable() {
        return pdfGenerator.isAvailable();
    }

    private PdfOptions buildOptions(PdfGenerationRequest request) {
        if (request == null) {
            return PdfOptions.defaultOptions();
        }

        return PdfOptions.builder()
                .pageSize(request.pageSize() != null ? request.pageSize() : "A4")
                .orientation(request.orientation() != null ? request.orientation() : "portrait")
                .marginTop(request.marginTop() != null ? request.marginTop() : 20)
                .marginBottom(request.marginBottom() != null ? request.marginBottom() : 20)
                .marginLeft(request.marginLeft() != null ? request.marginLeft() : 15)
                .marginRight(request.marginRight() != null ? request.marginRight() : 15)
                .build();
    }

    private String buildHtmlContent(Article article) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(escapeHtml(article.getTitle())).append("</h1>");
        html.append("<hr>");
        html.append("<div class=\"article-content\">").append(article.getContent()).append("</div>");
        return html.toString();
    }

    private String escapeHtml(String text) {
        if (text == null)
            return "";
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
