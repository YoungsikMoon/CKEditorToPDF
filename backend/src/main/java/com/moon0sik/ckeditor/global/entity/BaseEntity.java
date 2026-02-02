package com.moon0sik.ckeditor.global.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 모든 엔티티의 공통 필드를 정의하는 베이스 엔티티
 * - 멀티테넌시 지원 (company_seq)
 * - 감사 필드 (reg_id, reg_dt, upd_id, upd_dt)
 * - Soft Delete (is_active)
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @Column(name = "company_seq", nullable = false)
    private Long companySeq;

    @CreatedBy
    @Column(name = "reg_id", nullable = false, updatable = false, length = 50)
    private String regId;

    @CreatedDate
    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;

    @LastModifiedBy
    @Column(name = "upd_id", length = 50)
    private String updId;

    @LastModifiedDate
    @Column(name = "upd_dt")
    private LocalDateTime updDt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "note", length = 500)
    private String note;

    // Soft Delete
    public void deactivate() {
        this.isActive = false;
    }

    public void activate() {
        this.isActive = true;
    }

    // 테넌트 설정 (생성 시)
    protected void setCompanySeq(Long companySeq) {
        this.companySeq = companySeq;
    }

    protected void setNote(String note) {
        this.note = note;
    }
}
