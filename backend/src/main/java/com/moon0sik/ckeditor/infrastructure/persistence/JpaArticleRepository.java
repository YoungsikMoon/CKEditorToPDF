package com.moon0sik.ckeditor.infrastructure.persistence;

import com.moon0sik.ckeditor.domain.article.Article;
import com.moon0sik.ckeditor.domain.article.ArticleRepository;
import com.moon0sik.ckeditor.domain.article.ArticleStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JpaArticleRepository (Infrastructure Layer)
 * - ArticleRepository 인터페이스의 JPA 구현체
 * - Keyset Pagination 적용으로 성능 최적화
 */
@Repository
@RequiredArgsConstructor
public class JpaArticleRepository implements ArticleRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Article save(Article article) {
        if (article.getId() == null) {
            em.persist(article);
            return article;
        } else {
            return em.merge(article);
        }
    }

    @Override
    public Optional<Article> findById(Long id) {
        Article article = em.find(Article.class, id);
        if (article != null && article.getIsActive()) {
            return Optional.of(article);
        }
        return Optional.empty();
    }

    @Override
    public List<Article> findByCompanySeq(Long companySeq, Long cursor, int size) {
        String jpql = """
                SELECT a FROM Article a
                WHERE a.companySeq = :companySeq
                AND a.isActive = true
                AND (:cursor IS NULL OR a.id < :cursor)
                ORDER BY a.id DESC
                """;

        return em.createQuery(jpql, Article.class)
                .setParameter("companySeq", companySeq)
                .setParameter("cursor", cursor)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public List<Article> findByCompanySeqAndStatus(Long companySeq, ArticleStatus status, Long cursor, int size) {
        String jpql = """
                SELECT a FROM Article a
                WHERE a.companySeq = :companySeq
                AND a.status = :status
                AND a.isActive = true
                AND (:cursor IS NULL OR a.id < :cursor)
                ORDER BY a.id DESC
                """;

        return em.createQuery(jpql, Article.class)
                .setParameter("companySeq", companySeq)
                .setParameter("status", status)
                .setParameter("cursor", cursor)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public void delete(Article article) {
        // Soft Delete
        article.deactivate();
        em.merge(article);
    }

    @Override
    public List<Article> searchByTitle(Long companySeq, String keyword, Long cursor, int size) {
        String jpql = """
                SELECT a FROM Article a
                WHERE a.companySeq = :companySeq
                AND a.isActive = true
                AND LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                AND (:cursor IS NULL OR a.id < :cursor)
                ORDER BY a.id DESC
                """;

        return em.createQuery(jpql, Article.class)
                .setParameter("companySeq", companySeq)
                .setParameter("keyword", keyword)
                .setParameter("cursor", cursor)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public List<Article> findByAuthorId(Long authorId, Long cursor, int size) {
        String jpql = """
                SELECT a FROM Article a
                WHERE a.authorId = :authorId
                AND a.isActive = true
                AND (:cursor IS NULL OR a.id < :cursor)
                ORDER BY a.id DESC
                """;

        return em.createQuery(jpql, Article.class)
                .setParameter("authorId", authorId)
                .setParameter("cursor", cursor)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public boolean existsById(Long id) {
        String jpql = "SELECT COUNT(a) FROM Article a WHERE a.id = :id AND a.isActive = true";
        Long count = em.createQuery(jpql, Long.class)
                .setParameter("id", id)
                .getSingleResult();
        return count > 0;
    }
}
