package com.moon0sik.ckeditor.infrastructure.persistence;

import com.moon0sik.ckeditor.domain.company.Company;
import com.moon0sik.ckeditor.domain.company.CompanyRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 회사 JPA 리포지토리 (Infrastructure 구현체)
 */
public interface JpaCompanyRepository extends JpaRepository<Company, Long>, CompanyRepository {

    @Override
    Optional<Company> findByBusinessNumber(String businessNumber);

    @Override
    boolean existsByBusinessNumber(String businessNumber);
}
