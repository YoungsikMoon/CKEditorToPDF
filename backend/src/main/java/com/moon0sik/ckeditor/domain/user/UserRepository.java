package com.moon0sik.ckeditor.domain.user;

import java.util.Optional;

/**
 * 사용자 리포지토리 인터페이스 (DIP)
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailAndCompanySeq(String email, Long companySeq);

    boolean existsByEmail(String email);

    boolean existsByEmailAndCompanySeq(String email, Long companySeq);
}
