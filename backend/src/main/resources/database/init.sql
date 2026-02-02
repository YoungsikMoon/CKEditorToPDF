-- CKEditor PDF Export - Database Schema
-- PostgreSQL 18+
-- Created: 2026-01-31

-- =============================================
-- 1. 시스템 관리 테이블
-- =============================================

-- 1.1 companies (회사/테넌트)
CREATE TABLE IF NOT EXISTS companies (
    company_seq BIGSERIAL PRIMARY KEY,
    company_code VARCHAR(20) NOT NULL UNIQUE,
    company_name VARCHAR(100) NOT NULL,
    business_number VARCHAR(20),
    ceo_name VARCHAR(50),
    address VARCHAR(500),
    phone VARCHAR(20),
    email VARCHAR(100),
    logo_url VARCHAR(500),
    plan_type VARCHAR(20) DEFAULT 'BASIC',
    max_users INT DEFAULT 10,
    contract_start_date DATE,
    contract_end_date DATE,
    reg_id VARCHAR(50) NOT NULL DEFAULT 'SYSTEM',
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    upd_id VARCHAR(50),
    upd_dt TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true,
    note VARCHAR(500)
);

CREATE INDEX IF NOT EXISTS idx_companies_code ON companies(company_code);
CREATE INDEX IF NOT EXISTS idx_companies_active ON companies(is_active);

-- 1.2 users (사용자)
CREATE TABLE IF NOT EXISTS users (
    user_seq BIGSERIAL PRIMARY KEY,
    company_seq BIGINT NOT NULL REFERENCES companies(company_seq),
    user_id VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    user_name VARCHAR(50) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    dept_name VARCHAR(100),
    position VARCHAR(50),
    last_login_at TIMESTAMP,
    login_fail_count INT DEFAULT 0,
    password_changed_at TIMESTAMP,
    is_locked BOOLEAN DEFAULT false,
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    upd_id VARCHAR(50),
    upd_dt TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true,
    note VARCHAR(500),
    UNIQUE(company_seq, user_id)
);

CREATE INDEX IF NOT EXISTS idx_users_company ON users(company_seq);
CREATE INDEX IF NOT EXISTS idx_users_login ON users(company_seq, user_id, is_active);

-- 1.3 roles (역할)
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    company_seq BIGINT NOT NULL REFERENCES companies(company_seq),
    role_code VARCHAR(20) NOT NULL,
    role_name VARCHAR(50) NOT NULL,
    role_desc VARCHAR(200),
    is_system_role BOOLEAN DEFAULT false,
    role_order INT DEFAULT 0,
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    upd_id VARCHAR(50),
    upd_dt TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true,
    note VARCHAR(500),
    UNIQUE(company_seq, role_code)
);

CREATE INDEX IF NOT EXISTS idx_roles_company ON roles(company_seq);

-- 1.4 menus (메뉴/기능)
CREATE TABLE IF NOT EXISTS menus (
    id BIGSERIAL PRIMARY KEY,
    menu_code VARCHAR(50) NOT NULL UNIQUE,
    menu_name VARCHAR(100) NOT NULL,
    menu_desc VARCHAR(200),
    parent_id BIGINT REFERENCES menus(id),
    menu_level INT DEFAULT 1,
    menu_order INT DEFAULT 0,
    menu_url VARCHAR(200),
    menu_icon VARCHAR(50),
    is_visible BOOLEAN DEFAULT true,
    is_active BOOLEAN NOT NULL DEFAULT true,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_menus_parent ON menus(parent_id);
CREATE INDEX IF NOT EXISTS idx_menus_code ON menus(menu_code);

-- 1.5 role_menu_permissions (역할-메뉴 권한)
CREATE TABLE IF NOT EXISTS role_menu_permissions (
    id BIGSERIAL PRIMARY KEY,
    role_id BIGINT NOT NULL REFERENCES roles(id),
    menu_id BIGINT NOT NULL REFERENCES menus(id),
    can_create BOOLEAN DEFAULT false,
    can_read BOOLEAN DEFAULT false,
    can_update BOOLEAN DEFAULT false,
    can_delete BOOLEAN DEFAULT false,
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    upd_id VARCHAR(50),
    upd_dt TIMESTAMP,
    UNIQUE(role_id, menu_id)
);

CREATE INDEX IF NOT EXISTS idx_role_menu_perm_role ON role_menu_permissions(role_id);

-- 1.6 user_roles (사용자-역할 매핑)
CREATE TABLE IF NOT EXISTS user_roles (
    id BIGSERIAL PRIMARY KEY,
    user_seq BIGINT NOT NULL REFERENCES users(user_seq),
    role_id BIGINT NOT NULL REFERENCES roles(id),
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(user_seq, role_id)
);

CREATE INDEX IF NOT EXISTS idx_user_roles_user ON user_roles(user_seq);

-- =============================================
-- 2. 핵심 비즈니스 테이블
-- =============================================

-- 2.1 article_categories (게시글 카테고리)
CREATE TABLE IF NOT EXISTS article_categories (
    id BIGSERIAL PRIMARY KEY,
    company_seq BIGINT NOT NULL REFERENCES companies(company_seq),
    category_name VARCHAR(100) NOT NULL,
    category_code VARCHAR(50),
    category_desc VARCHAR(200),
    parent_id BIGINT REFERENCES article_categories(id),
    category_order INT DEFAULT 0,
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    upd_id VARCHAR(50),
    upd_dt TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true,
    note VARCHAR(500)
);

CREATE INDEX IF NOT EXISTS idx_article_categories_company ON article_categories(company_seq);

-- 2.2 articles (게시글) - 핵심 테이블
CREATE TABLE IF NOT EXISTS articles (
    id BIGSERIAL PRIMARY KEY,
    company_seq BIGINT NOT NULL REFERENCES companies(company_seq),
    category_id BIGINT REFERENCES article_categories(id),
    author_id BIGINT NOT NULL REFERENCES users(user_seq),
    title VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    content_text TEXT,
    content_hash VARCHAR(64),
    status VARCHAR(20) DEFAULT 'DRAFT',
    is_pinned BOOLEAN DEFAULT false,
    is_private BOOLEAN DEFAULT false,
    view_count INT DEFAULT 0,
    published_at TIMESTAMP,
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    upd_id VARCHAR(50),
    upd_dt TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true,
    note VARCHAR(500)
);

CREATE INDEX IF NOT EXISTS idx_articles_company ON articles(company_seq);
CREATE INDEX IF NOT EXISTS idx_articles_author ON articles(author_id);
CREATE INDEX IF NOT EXISTS idx_articles_category ON articles(category_id);
CREATE INDEX IF NOT EXISTS idx_articles_status ON articles(company_seq, status, is_active);
CREATE INDEX IF NOT EXISTS idx_articles_cursor ON articles(company_seq, id DESC);
CREATE INDEX IF NOT EXISTS idx_articles_title_fts ON articles USING gin(to_tsvector('simple', title));

-- 2.3 article_attachments (첨부파일)
CREATE TABLE IF NOT EXISTS article_attachments (
    id BIGSERIAL PRIMARY KEY,
    company_seq BIGINT NOT NULL REFERENCES companies(company_seq),
    article_id BIGINT NOT NULL REFERENCES articles(id),
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100),
    is_image BOOLEAN DEFAULT false,
    image_width INT,
    image_height INT,
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    is_active BOOLEAN NOT NULL DEFAULT true
);

CREATE INDEX IF NOT EXISTS idx_article_attachments_article ON article_attachments(article_id);

-- 2.4 pdf_generation_jobs (PDF 생성 작업)
CREATE TABLE IF NOT EXISTS pdf_generation_jobs (
    id BIGSERIAL PRIMARY KEY,
    company_seq BIGINT NOT NULL REFERENCES companies(company_seq),
    article_id BIGINT NOT NULL REFERENCES articles(id),
    requested_by BIGINT NOT NULL REFERENCES users(user_seq),
    job_id VARCHAR(36) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    file_path VARCHAR(500),
    file_size BIGINT,
    error_message TEXT,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    duration_ms INT,
    content_hash VARCHAR(64),
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_pdf_jobs_article ON pdf_generation_jobs(article_id);
CREATE INDEX IF NOT EXISTS idx_pdf_jobs_status ON pdf_generation_jobs(status);
CREATE INDEX IF NOT EXISTS idx_pdf_jobs_hash ON pdf_generation_jobs(article_id, content_hash);

-- 2.5 pdf_templates (PDF 템플릿)
CREATE TABLE IF NOT EXISTS pdf_templates (
    id BIGSERIAL PRIMARY KEY,
    company_seq BIGINT NOT NULL REFERENCES companies(company_seq),
    template_name VARCHAR(100) NOT NULL,
    template_code VARCHAR(50),
    is_default BOOLEAN DEFAULT false,
    page_size VARCHAR(10) DEFAULT 'A4',
    orientation VARCHAR(10) DEFAULT 'PORTRAIT',
    margin_top INT DEFAULT 20,
    margin_bottom INT DEFAULT 20,
    margin_left INT DEFAULT 15,
    margin_right INT DEFAULT 15,
    header_html TEXT,
    footer_html TEXT,
    show_page_number BOOLEAN DEFAULT true,
    custom_css TEXT,
    reg_id VARCHAR(50) NOT NULL,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    upd_id VARCHAR(50),
    upd_dt TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true,
    note VARCHAR(500)
);

CREATE INDEX IF NOT EXISTS idx_pdf_templates_company ON pdf_templates(company_seq);

-- =============================================
-- 3. 공통 코드 테이블
-- =============================================

CREATE TABLE IF NOT EXISTS common_codes (
    id BIGSERIAL PRIMARY KEY,
    code_group VARCHAR(50) NOT NULL UNIQUE,
    code_group_name VARCHAR(100) NOT NULL,
    code_group_desc VARCHAR(200),
    is_system BOOLEAN DEFAULT false,
    is_active BOOLEAN NOT NULL DEFAULT true,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS common_code_details (
    id BIGSERIAL PRIMARY KEY,
    code_group_id BIGINT NOT NULL REFERENCES common_codes(id),
    code VARCHAR(50) NOT NULL,
    code_name VARCHAR(100) NOT NULL,
    code_desc VARCHAR(200),
    code_order INT DEFAULT 0,
    is_default BOOLEAN DEFAULT false,
    extra_value1 VARCHAR(100),
    extra_value2 VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT true,
    reg_dt TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(code_group_id, code)
);

CREATE INDEX IF NOT EXISTS idx_common_code_details_group ON common_code_details(code_group_id);

-- =============================================
-- 4. 로그 테이블
-- =============================================

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    company_seq BIGINT,
    user_seq BIGINT,
    user_id VARCHAR(50),
    action_type VARCHAR(20) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT,
    action_desc VARCHAR(500),
    old_value TEXT,
    new_value TEXT,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    request_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_audit_logs_company ON audit_logs(company_seq);
CREATE INDEX IF NOT EXISTS idx_audit_logs_user ON audit_logs(user_seq);
CREATE INDEX IF NOT EXISTS idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_date ON audit_logs(created_at);

CREATE TABLE IF NOT EXISTS login_history (
    id BIGSERIAL PRIMARY KEY,
    company_seq BIGINT,
    user_seq BIGINT,
    user_id VARCHAR(50) NOT NULL,
    login_type VARCHAR(20) NOT NULL,
    login_result VARCHAR(20) NOT NULL,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_login_history_user ON login_history(user_seq);
CREATE INDEX IF NOT EXISTS idx_login_history_date ON login_history(created_at);

-- =============================================
-- 5. 초기 데이터
-- =============================================

-- 메뉴 초기 데이터
INSERT INTO menus (menu_code, menu_name, menu_level, menu_order, menu_url, menu_icon) VALUES
('DASHBOARD', '대시보드', 1, 1, '/dashboard', 'LayoutDashboard'),
('ARTICLE', '게시글 관리', 1, 2, '/articles', 'FileText'),
('ARTICLE_LIST', '게시글 목록', 2, 1, '/articles', 'List'),
('ARTICLE_CREATE', '게시글 작성', 2, 2, '/articles/new', 'Plus'),
('PDF', 'PDF 관리', 1, 3, '/pdf', 'FileOutput'),
('SETTING', '설정', 1, 4, '/settings', 'Settings'),
('USER_MGMT', '사용자 관리', 2, 1, '/settings/users', 'Users'),
('ROLE_MGMT', '역할 관리', 2, 2, '/settings/roles', 'Shield')
ON CONFLICT (menu_code) DO NOTHING;

-- 메뉴 계층 구조 설정
UPDATE menus SET parent_id = (SELECT id FROM menus WHERE menu_code = 'ARTICLE') 
WHERE menu_code IN ('ARTICLE_LIST', 'ARTICLE_CREATE') AND parent_id IS NULL;

UPDATE menus SET parent_id = (SELECT id FROM menus WHERE menu_code = 'SETTING') 
WHERE menu_code IN ('USER_MGMT', 'ROLE_MGMT') AND parent_id IS NULL;

-- 공통 코드 초기 데이터
INSERT INTO common_codes (code_group, code_group_name, is_system) VALUES
('ARTICLE_STATUS', '게시글 상태', true),
('PDF_STATUS', 'PDF 생성 상태', true)
ON CONFLICT (code_group) DO NOTHING;

-- 게시글 상태 코드
INSERT INTO common_code_details (code_group_id, code, code_name, code_order)
SELECT id, 'DRAFT', '임시저장', 1 FROM common_codes WHERE code_group = 'ARTICLE_STATUS'
ON CONFLICT (code_group_id, code) DO NOTHING;

INSERT INTO common_code_details (code_group_id, code, code_name, code_order)
SELECT id, 'PUBLISHED', '발행됨', 2 FROM common_codes WHERE code_group = 'ARTICLE_STATUS'
ON CONFLICT (code_group_id, code) DO NOTHING;

INSERT INTO common_code_details (code_group_id, code, code_name, code_order)
SELECT id, 'ARCHIVED', '보관됨', 3 FROM common_codes WHERE code_group = 'ARTICLE_STATUS'
ON CONFLICT (code_group_id, code) DO NOTHING;

-- PDF 상태 코드
INSERT INTO common_code_details (code_group_id, code, code_name, code_order)
SELECT id, 'PENDING', '대기중', 1 FROM common_codes WHERE code_group = 'PDF_STATUS'
ON CONFLICT (code_group_id, code) DO NOTHING;

INSERT INTO common_code_details (code_group_id, code, code_name, code_order)
SELECT id, 'PROCESSING', '생성중', 2 FROM common_codes WHERE code_group = 'PDF_STATUS'
ON CONFLICT (code_group_id, code) DO NOTHING;

INSERT INTO common_code_details (code_group_id, code, code_name, code_order)
SELECT id, 'COMPLETED', '완료', 3 FROM common_codes WHERE code_group = 'PDF_STATUS'
ON CONFLICT (code_group_id, code) DO NOTHING;

INSERT INTO common_code_details (code_group_id, code, code_name, code_order)
SELECT id, 'FAILED', '실패', 4 FROM common_codes WHERE code_group = 'PDF_STATUS'
ON CONFLICT (code_group_id, code) DO NOTHING;

-- 테스트용 회사 데이터 (명시적 ID 지정)
INSERT INTO companies (company_seq, company_code, company_name, reg_id)
OVERRIDING SYSTEM VALUE VALUES
(1, 'DEFAULT', '기본 회사', 'SYSTEM')
ON CONFLICT (company_code) DO NOTHING;

-- 시퀀스 재설정
SELECT setval('companies_company_seq_seq', (SELECT COALESCE(MAX(company_seq), 1) FROM companies));

-- 테스트용 관리자 (명시적 user_seq=1, 비밀번호: admin123 - BCrypt)
INSERT INTO users (user_seq, company_seq, user_id, password, user_name, email, reg_id)
OVERRIDING SYSTEM VALUE VALUES
(1, 1, 'admin', '$2a$10$N.Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y6Y', '관리자', 'admin@example.com', 'SYSTEM')
ON CONFLICT (company_seq, user_id) DO NOTHING;

-- 시퀀스 재설정
SELECT setval('users_user_seq_seq', (SELECT COALESCE(MAX(user_seq), 1) FROM users));

SELECT 'Database initialized successfully!' AS result;
