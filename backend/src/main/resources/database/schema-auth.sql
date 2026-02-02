-- =====================================================
-- JWT 인증 테이블 DDL (PostgreSQL)
-- =====================================================

-- 1. 회사 테이블
CREATE TABLE IF NOT EXISTS companies (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    business_number VARCHAR(20) UNIQUE,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    reg_dt          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    upd_dt          TIMESTAMP,
    is_active       BOOLEAN NOT NULL DEFAULT true
);

COMMENT ON TABLE companies IS '회사 (멀티테넌시 기준)';
COMMENT ON COLUMN companies.name IS '회사명';
COMMENT ON COLUMN companies.business_number IS '사업자번호 (고유)';
COMMENT ON COLUMN companies.status IS 'PENDING, ACTIVE, SUSPENDED';

-- 2. 사용자 테이블
CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL PRIMARY KEY,
    company_seq     BIGINT NOT NULL REFERENCES companies(id),
    email           VARCHAR(255) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    name            VARCHAR(50) NOT NULL,
    role            VARCHAR(20) NOT NULL DEFAULT 'USER',
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    login_fail_count INT NOT NULL DEFAULT 0,
    last_login_dt   TIMESTAMP,
    reg_dt          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    upd_dt          TIMESTAMP,
    is_active       BOOLEAN NOT NULL DEFAULT true
);

COMMENT ON TABLE users IS '사용자';
COMMENT ON COLUMN users.company_seq IS '회사 FK';
COMMENT ON COLUMN users.email IS '이메일 (로그인 ID)';
COMMENT ON COLUMN users.password IS 'BCrypt 암호화 비밀번호';
COMMENT ON COLUMN users.role IS 'SUPER_ADMIN, ADMIN, MANAGER, USER';
COMMENT ON COLUMN users.status IS 'PENDING, ACTIVE, LOCKED';
COMMENT ON COLUMN users.login_fail_count IS '로그인 실패 횟수 (5회시 잠금)';

-- 인덱스
CREATE INDEX IF NOT EXISTS idx_users_company_seq ON users(company_seq);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
