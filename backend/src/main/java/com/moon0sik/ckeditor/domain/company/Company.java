package com.moon0sik.ckeditor.domain.company;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 회사 엔티티 (Aggregate Root)
 * - 멀티테넌시의 기준이 되는 엔티티
 * - 회사 가입 시 자동으로 Admin 계정 생성
 */
@Entity
@Table(name = "companies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "business_number", length = 20)
    private String businessNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CompanyStatus status;

    @CreatedDate
    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;

    @LastModifiedDate
    @Column(name = "upd_dt")
    private LocalDateTime updDt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Builder
    private Company(String name, String businessNumber) {
        this.name = name;
        this.businessNumber = businessNumber;
        this.status = CompanyStatus.ACTIVE; // 포트폴리오용: 바로 활성화
        this.isActive = true;
    }

    /**
     * 회사 생성 팩토리 메서드
     */
    public static Company create(String name, String businessNumber) {
        return Company.builder()
                .name(name)
                .businessNumber(businessNumber)
                .build();
    }

    public void activate() {
        this.status = CompanyStatus.ACTIVE;
    }

    public void suspend() {
        this.status = CompanyStatus.SUSPENDED;
    }

    public void deactivate() {
        this.isActive = false;
    }
}
