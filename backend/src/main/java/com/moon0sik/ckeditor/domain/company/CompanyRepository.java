package com.moon0sik.ckeditor.domain.company;

import java.util.Optional;

/**
 * 회사 리포지토리 인터페이스 (DIP)
 */
public interface CompanyRepository {

    Company save(Company company);

    Optional<Company> findById(Long id);

    Optional<Company> findByBusinessNumber(String businessNumber);

    boolean existsByBusinessNumber(String businessNumber);
}
