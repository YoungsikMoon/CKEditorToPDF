package com.moon0sik.ckeditor.domain.user;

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
 * 사용자 엔티티
 * - 회사(Company)에 소속된 사용자
 * - JWT 인증의 주체
 */
@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = { "email" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_seq", nullable = false)
    private Long companySeq;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UserStatus status;

    @Column(name = "login_fail_count", nullable = false)
    private Integer loginFailCount = 0;

    @Column(name = "last_login_dt")
    private LocalDateTime lastLoginDt;

    @CreatedDate
    @Column(name = "reg_dt", nullable = false, updatable = false)
    private LocalDateTime regDt;

    @LastModifiedDate
    @Column(name = "upd_dt")
    private LocalDateTime updDt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Builder
    private User(Long companySeq, String email, String password, String name, Role role) {
        this.companySeq = companySeq;
        this.email = email;
        this.password = password;
        this.name = name;
        this.role = role;
        this.status = UserStatus.ACTIVE; // 포트폴리오용: 바로 활성화
        this.loginFailCount = 0;
        this.isActive = true;
    }

    /**
     * 사용자 생성 팩토리 메서드
     */
    public static User create(Long companySeq, String email, String encodedPassword, String name, Role role) {
        return User.builder()
                .companySeq(companySeq)
                .email(email)
                .password(encodedPassword)
                .name(name)
                .role(role)
                .build();
    }

    /**
     * Admin 사용자 생성 (회사 가입 시)
     */
    public static User createAdmin(Long companySeq, String email, String encodedPassword, String name) {
        return create(companySeq, email, encodedPassword, name, Role.ADMIN);
    }

    /**
     * 로그인 성공 처리
     */
    public void loginSuccess() {
        this.loginFailCount = 0;
        this.lastLoginDt = LocalDateTime.now();
    }

    /**
     * 로그인 실패 처리 (5회 실패 시 계정 잠금)
     */
    public void loginFail() {
        this.loginFailCount++;
        if (this.loginFailCount >= 5) {
            this.status = UserStatus.LOCKED;
        }
    }

    /**
     * 계정 잠금 해제
     */
    public void unlock() {
        this.status = UserStatus.ACTIVE;
        this.loginFailCount = 0;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public boolean isLocked() {
        return this.status == UserStatus.LOCKED;
    }
}
