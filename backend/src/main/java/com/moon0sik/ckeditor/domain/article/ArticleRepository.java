package com.moon0sik.ckeditor.domain.article;

import java.util.List;
import java.util.Optional;

/**
 * ArticleRepository Interface (Domain Layer)
 * - 도메인 계층에 정의되어 인프라 계층에서 구현
 * - DDD의 Repository 패턴 적용
 */
public interface ArticleRepository {

    /**
     * 게시글 저장
     */
    Article save(Article article);

    /**
     * ID로 게시글 조회
     */
    Optional<Article> findById(Long id);

    /**
     * 회사별 게시글 목록 조회 (Keyset Pagination)
     */
    List<Article> findByCompanySeq(Long companySeq, Long cursor, int size);

    /**
     * 회사별 + 상태별 게시글 조회
     */
    List<Article> findByCompanySeqAndStatus(Long companySeq, ArticleStatus status, Long cursor, int size);

    /**
     * 게시글 삭제 (Soft Delete)
     */
    void delete(Article article);

    /**
     * 제목으로 검색 (Full-Text Search)
     */
    List<Article> searchByTitle(Long companySeq, String keyword, Long cursor, int size);

    /**
     * 작성자별 게시글 조회
     */
    List<Article> findByAuthorId(Long authorId, Long cursor, int size);

    /**
     * 존재 여부 확인
     */
    boolean existsById(Long id);
}
