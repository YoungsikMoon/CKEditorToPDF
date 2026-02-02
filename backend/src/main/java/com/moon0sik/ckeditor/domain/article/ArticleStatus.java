package com.moon0sik.ckeditor.domain.article;

/**
 * 게시글 상태 Enum
 */
public enum ArticleStatus {
    DRAFT("임시저장"),
    PUBLISHED("발행됨"),
    ARCHIVED("보관됨");

    private final String description;

    ArticleStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
