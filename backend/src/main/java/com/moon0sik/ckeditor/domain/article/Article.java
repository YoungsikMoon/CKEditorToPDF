package com.moon0sik.ckeditor.domain.article;

import com.moon0sik.ckeditor.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * Article Aggregate Root
 * - 게시글 도메인의 핵심 엔티티
 * - 불변성 보장을 위한 비즈니스 메서드 제공
 */
@Entity
@Table(name = "articles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Article extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "content_text", columnDefinition = "TEXT")
    private String contentText;

    @Column(name = "content_hash", length = 64)
    private String contentHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ArticleStatus status = ArticleStatus.DRAFT;

    @Column(name = "is_pinned")
    private Boolean isPinned = false;

    @Column(name = "is_private")
    private Boolean isPrivate = false;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Builder
    public Article(Long companySeq, Long categoryId, Long authorId,
            String title, String content) {
        setCompanySeq(companySeq);
        this.categoryId = categoryId;
        this.authorId = authorId;
        this.title = title;
        this.content = content;
        this.contentText = stripHtml(content);
        this.contentHash = computeHash(content);
        this.status = ArticleStatus.DRAFT;
    }

    // === 비즈니스 메서드 ===

    /**
     * 게시글 수정
     */
    public void update(String title, String content, Long categoryId) {
        this.title = title;
        this.content = content;
        this.contentText = stripHtml(content);
        this.contentHash = computeHash(content);
        this.categoryId = categoryId;
    }

    /**
     * 게시글 발행
     */
    public void publish() {
        this.status = ArticleStatus.PUBLISHED;
        this.publishedAt = LocalDateTime.now();
    }

    /**
     * 게시글 보관
     */
    public void archive() {
        this.status = ArticleStatus.ARCHIVED;
    }

    /**
     * 조회수 증가
     */
    public void incrementViewCount() {
        this.viewCount++;
    }

    /**
     * 상단 고정 토글
     */
    public void togglePin() {
        this.isPinned = !this.isPinned;
    }

    /**
     * 비공개 토글
     */
    public void togglePrivate() {
        this.isPrivate = !this.isPrivate;
    }

    // === Private Helper Methods ===

    private String stripHtml(String html) {
        if (html == null)
            return null;
        return html.replaceAll("<[^>]*>", "").trim();
    }

    private String computeHash(String content) {
        if (content == null)
            return null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(content.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}
