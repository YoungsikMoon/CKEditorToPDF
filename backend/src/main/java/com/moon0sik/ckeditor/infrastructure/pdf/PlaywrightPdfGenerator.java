package com.moon0sik.ckeditor.infrastructure.pdf;

import com.moon0sik.ckeditor.domain.pdf.PdfGenerator;
import com.moon0sik.ckeditor.domain.pdf.PdfOptions;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.Margin;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Playwright 기반 PDF 생성기 (Infrastructure Layer)
 * - Chromium 헤드리스 브라우저 사용
 * - 고품질 PDF 렌더링 (CSS, 폰트 완벽 지원)
 * - WYSIWYG 보장
 * - 성능 최적화: Page Pool, 로컬 폰트
 */
@Slf4j
@Component
public class PlaywrightPdfGenerator implements PdfGenerator {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext sharedContext;
    private Boolean available = null;
    private boolean initialized = false;

    // Page Pool (페이지 재사용으로 성능 향상)
    private static final int POOL_SIZE = 3;
    private BlockingQueue<Page> pagePool;

    /**
     * Lazy 초기화 - 첫 사용 시점에 Playwright 초기화
     */
    private synchronized void lazyInit() {
        if (initialized) {
            return;
        }
        initialized = true;

        try {
            log.info("Initializing Playwright PDF Generator (optimized)...");
            playwright = Playwright.create();
            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(true)
                            .setArgs(java.util.List.of(
                                    "--disable-gpu",
                                    "--disable-dev-shm-usage",
                                    "--no-sandbox")));

            // 공유 컨텍스트 생성 (컨텍스트 재사용)
            sharedContext = browser.newContext();

            // Page Pool 초기화
            pagePool = new ArrayBlockingQueue<>(POOL_SIZE);
            for (int i = 0; i < POOL_SIZE; i++) {
                pagePool.offer(sharedContext.newPage());
            }

            available = true;
            log.info("Playwright PDF Generator initialized with {} page pool", POOL_SIZE);
        } catch (Exception e) {
            log.warn("Playwright initialization failed: {}. PDF generation will be unavailable.", e.getMessage());
            available = false;
        }
    }

    @PreDestroy
    public void destroy() {
        if (pagePool != null) {
            pagePool.forEach(Page::close);
        }
        if (sharedContext != null) {
            try {
                sharedContext.close();
            } catch (Exception e) {
                log.warn("Error closing context: {}", e.getMessage());
            }
        }
        if (browser != null) {
            try {
                browser.close();
            } catch (Exception e) {
                log.warn("Error closing browser: {}", e.getMessage());
            }
        }
        if (playwright != null) {
            try {
                playwright.close();
            } catch (Exception e) {
                log.warn("Error closing playwright: {}", e.getMessage());
            }
        }
        log.info("Playwright PDF Generator destroyed");
    }

    @Override
    public byte[] generate(String htmlContent, PdfOptions options) {
        lazyInit();

        if (!Boolean.TRUE.equals(available)) {
            throw new IllegalStateException(
                    "PDF Generator is not available. Please install Playwright browsers with: mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -Dexec.args=\"install chromium\"");
        }

        String fullHtml = wrapWithTemplate(htmlContent);
        Page page = null;

        try {
            // Page Pool에서 페이지 가져오기 (최대 5초 대기)
            page = pagePool.poll(5, TimeUnit.SECONDS);
            if (page == null) {
                // Pool이 비어있으면 새 페이지 생성
                page = sharedContext.newPage();
                log.debug("Created new page (pool exhausted)");
            }

            long start = System.currentTimeMillis();

            // HTML 컨텐츠 설정 (외부 이미지 로딩 완료까지 대기)
            page.setContent(fullHtml, new Page.SetContentOptions()
                    .setWaitUntil(com.microsoft.playwright.options.WaitUntilState.NETWORKIDLE));

            // PDF 생성
            Page.PdfOptions pdfOptions = new Page.PdfOptions()
                    .setFormat(options.getPageSize())
                    .setLandscape("landscape".equalsIgnoreCase(options.getOrientation()))
                    .setMargin(new Margin()
                            .setTop(options.getMarginTop() + "mm")
                            .setBottom(options.getMarginBottom() + "mm")
                            .setLeft(options.getMarginLeft() + "mm")
                            .setRight(options.getMarginRight() + "mm"))
                    .setPrintBackground(options.isPrintBackground());

            if (options.isDisplayHeaderFooter()) {
                pdfOptions.setDisplayHeaderFooter(true)
                        .setHeaderTemplate(options.getHeaderTemplate())
                        .setFooterTemplate(options.getFooterTemplate());
            }

            byte[] pdf = page.pdf(pdfOptions);
            long elapsed = System.currentTimeMillis() - start;
            log.info("PDF generated in {}ms, size: {} bytes", elapsed, pdf.length);
            return pdf;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("PDF generation interrupted", e);
        } catch (Exception e) {
            log.error("PDF generation failed: {}", e.getMessage(), e);
            throw new RuntimeException("PDF generation failed", e);
        } finally {
            // 페이지를 Pool에 반환
            if (page != null) {
                try {
                    // 페이지 초기화 후 반환
                    page.setContent("<html><body></body></html>");
                    if (!pagePool.offer(page)) {
                        // Pool이 가득 차면 페이지 닫기
                        page.close();
                    }
                } catch (Exception e) {
                    log.warn("Error returning page to pool: {}", e.getMessage());
                }
            }
        }
    }

    @Override
    public boolean isAvailable() {
        lazyInit();
        return Boolean.TRUE.equals(available);
    }

    /**
     * HTML 컨텐츠를 완전한 HTML 문서로 래핑 (인라인 폰트 사용 - 네트워크 의존성 제거)
     */
    private String wrapWithTemplate(String htmlContent) {
        return """
                <!DOCTYPE html>
                <html lang="ko">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <style>
                        @font-face {
                            font-family: 'NotoSansKR';
                            src: local('Noto Sans KR'), local('NotoSansKR-Regular'),
                                 local('Malgun Gothic'), local('맑은 고딕');
                            font-weight: 400;
                        }
                        @font-face {
                            font-family: 'NotoSansKR';
                            src: local('Noto Sans KR Bold'), local('NotoSansKR-Bold'),
                                 local('Malgun Gothic Bold');
                            font-weight: 700;
                        }
                        * {
                            margin: 0;
                            padding: 0;
                            box-sizing: border-box;
                        }
                        body {
                            font-family: 'NotoSansKR', 'Malgun Gothic', '맑은 고딕', -apple-system, sans-serif;
                            font-size: 11pt;
                            line-height: 1.8;
                            color: #1e293b;
                            background: white;
                        }
                        h1 { font-size: 24pt; font-weight: 700; margin: 0.5em 0; color: #0f172a; }
                        h2 { font-size: 18pt; font-weight: 600; margin: 0.5em 0; color: #1e293b; }
                        h3 { font-size: 14pt; font-weight: 500; margin: 0.5em 0; color: #334155; }
                        h4 { font-size: 12pt; font-weight: 500; margin: 0.5em 0; color: #475569; }
                        p { margin: 0.5em 0; }
                        ul, ol { margin: 0.5em 0 0.5em 1.5em; }
                        li { margin: 0.25em 0; }
                        blockquote {
                            border-left: 4px solid #3b82f6;
                            background: #f8fafc;
                            padding: 1em 1.5em;
                            margin: 1em 0;
                            font-style: italic;
                        }
                        pre, code {
                            font-family: 'Consolas', 'Monaco', monospace;
                            background: #1e293b;
                            color: #e2e8f0;
                            padding: 0.2em 0.4em;
                            border-radius: 4px;
                            font-size: 10pt;
                        }
                        pre {
                            padding: 1em;
                            overflow-x: auto;
                        }
                        table {
                            border-collapse: collapse;
                            width: 100%%;
                            margin: 1em 0;
                        }
                        th, td {
                            border: 1px solid #e2e8f0;
                            padding: 0.5em 1em;
                            text-align: left;
                        }
                        th {
                            background: #f1f5f9;
                            font-weight: 600;
                        }
                        img {
                            max-width: 100%%;
                            height: auto;
                        }
                        hr {
                            border: none;
                            border-top: 2px solid #e2e8f0;
                            margin: 2em 0;
                        }
                        a {
                            color: #3b82f6;
                            text-decoration: none;
                        }
                        .todo-list { list-style: none; padding-left: 0; }
                        .todo-list li::before { content: "☐ "; }
                        .todo-list li.checked::before { content: "☑ "; }
                    </style>
                </head>
                <body>
                    %s
                </body>
                </html>
                """
                .formatted(htmlContent);
    }
}
