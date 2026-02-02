package com.moon0sik.ckeditor.application.dto;

import com.moon0sik.ckeditor.domain.article.Article;
import com.moon0sik.ckeditor.domain.article.ArticleStatus;

import java.time.LocalDateTime;

/**
 * 게시글 응답 DTO
 */
public record ArticleResponse(
        Long id,
        Long companySeq,
        Long categoryId,
        Long authorId,
        String title,
        String content,
        ArticleStatus status,
        Boolean isPinned,
        Boolean isPrivate,
        Integer viewCount,
        LocalDateTime publishedAt,
        LocalDateTime regDt,
        LocalDateTime updDt) {
    public static ArticleResponse from(Article article) {
        return new ArticleResponse(
                article.getId(),
                article.getCompanySeq(),
                article.getCategoryId(),
                article.getAuthorId(),
                article.getTitle(),
                article.getContent(),
                article.getStatus(),
                article.getIsPinned(),
                article.getIsPrivate(),
                article.getViewCount(),
                article.getPublishedAt(),
                article.getRegDt(),
                article.getUpdDt());
    }
}
