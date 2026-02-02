package com.moon0sik.ckeditor.application;

import com.moon0sik.ckeditor.application.dto.ArticleResponse;
import com.moon0sik.ckeditor.application.dto.CreateArticleRequest;
import com.moon0sik.ckeditor.domain.article.Article;
import com.moon0sik.ckeditor.domain.article.ArticleRepository;
import com.moon0sik.ckeditor.domain.article.ArticleStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ArticleApplicationService (Application Layer)
 * - 유스케이스 정의
 * - 트랜잭션 경계
 * - 도메인 객체 조합
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleApplicationService {

    private final ArticleRepository articleRepository;

    /**
     * 게시글 생성
     */
    @Transactional
    public ArticleResponse createArticle(Long companySeq, Long authorId, CreateArticleRequest request) {
        Article article = Article.builder()
                .companySeq(companySeq)
                .authorId(authorId)
                .title(request.title())
                .content(request.content())
                .categoryId(request.categoryId())
                .build();

        Article saved = articleRepository.save(article);
        return ArticleResponse.from(saved);
    }

    /**
     * 게시글 단건 조회
     */
    @Cacheable(value = "articles", key = "#id", unless = "#result == null")
    public ArticleResponse getArticle(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다: " + id));

        // 조회수 증가는 별도 메서드로 분리 권장
        return ArticleResponse.from(article);
    }

    /**
     * 게시글 목록 조회 (Keyset Pagination)
     */
    public List<ArticleResponse> getArticles(Long companySeq, Long cursor, int size) {
        return articleRepository.findByCompanySeq(companySeq, cursor, size)
                .stream()
                .map(ArticleResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 상태별 게시글 조회
     */
    public List<ArticleResponse> getArticlesByStatus(Long companySeq, ArticleStatus status, Long cursor, int size) {
        return articleRepository.findByCompanySeqAndStatus(companySeq, status, cursor, size)
                .stream()
                .map(ArticleResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 게시글 수정
     */
    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public ArticleResponse updateArticle(Long id, CreateArticleRequest request) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다: " + id));

        article.update(request.title(), request.content(), request.categoryId());
        return ArticleResponse.from(article);
    }

    /**
     * 게시글 발행
     */
    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public ArticleResponse publishArticle(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다: " + id));

        article.publish();
        return ArticleResponse.from(article);
    }

    /**
     * 게시글 삭제 (Soft Delete)
     */
    @Transactional
    @CacheEvict(value = "articles", key = "#id")
    public void deleteArticle(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다: " + id));

        articleRepository.delete(article);
    }

    /**
     * 게시글 검색
     */
    public List<ArticleResponse> searchArticles(Long companySeq, String keyword, Long cursor, int size) {
        return articleRepository.searchByTitle(companySeq, keyword, cursor, size)
                .stream()
                .map(ArticleResponse::from)
                .collect(Collectors.toList());
    }
}
