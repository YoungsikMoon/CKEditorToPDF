package com.moon0sik.ckeditor.infrastructure.persistence;

import com.moon0sik.ckeditor.domain.user.User;
import com.moon0sik.ckeditor.domain.user.UserRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 사용자 JPA 리포지토리 (Infrastructure 구현체)
 */
public interface JpaUserRepository extends JpaRepository<User, Long>, UserRepository {

    @Override
    Optional<User> findByEmail(String email);

    @Override
    Optional<User> findByEmailAndCompanySeq(String email, Long companySeq);

    @Override
    boolean existsByEmail(String email);

    @Override
    boolean existsByEmailAndCompanySeq(String email, Long companySeq);
}
