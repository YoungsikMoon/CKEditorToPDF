# CKEditor PDF Export Solution

> **포트폴리오 수준의 Full-Stack 프로젝트**  
> CKEditor로 작성한 게시글을 고품질 PDF로 변환하는 솔루션

![Tech Stack](https://img.shields.io/badge/Spring_Boot-3.4.2-6DB33F?logo=springboot)
![Tech Stack](https://img.shields.io/badge/Vue.js-3.5-4FC08D?logo=vuedotjs)
![Tech Stack](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql)
![Tech Stack](https://img.shields.io/badge/Playwright-1.41-2EAD33?logo=playwright)

---

## 🎯 핵심 가치

| 구분             | 내용                                        |
| ---------------- | ------------------------------------------- |
| **WYSIWYG PDF**  | CKEditor 화면과 100% 동일한 PDF 출력        |
| **한글 폰트**    | Noto Sans KR 완벽 지원                      |
| **DDD 아키텍처** | Domain → Application → Interfaces 계층 분리 |
| **성능 최적화**  | Keyset Pagination (OFFSET 안티패턴 회피)    |

---

## 🛠️ 기술 스택

### Backend

- **Spring Boot 3.4.2** + Java 21
- **PostgreSQL** - 멀티테넌시 지원 스키마
- **Playwright** - Chromium 기반 PDF 렌더링
- **QueryDSL** - 타입 안전한 동적 쿼리

### Frontend

- **Vue.js 3** + TypeScript
- **FSD (Feature-Sliced Design)** - 아키텍처 표준
- **CKEditor 5** - GPL 라이선스 25+ 플러그인
- **Vite 7** - 번들러

---

## 🚀 Quick Start

```bash
# 1. 데이터베이스 초기화
psql -h your-server-ip -d ckeditor -U postgres -f database/init.sql

# 2. 백엔드 실행
cd backend && ./gradlew bootRun

# 3. 프론트엔드 실행
cd frontend && npm install && npm run dev

# 4. 접속
# Frontend: http://localhost:15173
# Backend:  http://localhost:18080
# Swagger:  http://localhost:18080/swagger-ui.html
```

---

## 📁 프로젝트 구조

```
CKEditMoon/
├── backend/                    # Spring Boot (DDD)
│   ├── domain/                 # 도메인 객체, Repository 인터페이스
│   │   ├── article/           # Article Aggregate Root
│   │   └── pdf/               # PDF 생성 인터페이스
│   ├── application/           # 유스케이스, 서비스
│   ├── infrastructure/        # JPA, Playwright 구현체
│   └── interfaces/            # REST API Controller
├── frontend/                   # Vue.js (FSD)
│   ├── pages/                 # 라우트 페이지
│   ├── features/              # 기능 모듈
│   │   └── article-editor/   # CKEditor 통합
│   └── entities/              # 도메인 모델, API
└── database/                   # SQL 스키마
```

---

## 🔥 면접 어필 포인트

### 1. DDD 아키텍처

- **Aggregate Root** 패턴 적용 (`Article`)
- **DIP (의존성 역전)**: `PdfGenerator` 인터페이스 → `PlaywrightPdfGenerator` 구현체
- **Rich Domain Model**: `Article.publish()`, `Article.archive()`

### 2. 성능 최적화

- **Keyset Pagination**: OFFSET 대신 커서 기반 페이징
  ```sql
  WHERE id < :lastId ORDER BY id DESC LIMIT 20
  ```
- **Content Hash 캐싱**: 동일 컨텐츠 PDF 재생성 방지

### 3. 멀티테넌시

- `X-Company-Seq` 헤더 기반 데이터 격리
- AOP를 통한 자동 컨텍스트 주입

### 4. PDF 렌더링

- Playwright Chromium 기반 고품질 렌더링
- HTML → PDF 변환 (CSS, 폰트 100% 호환)

---

## 📊 API 명세

| Method  | Endpoint                     | 설명               |
| ------- | ---------------------------- | ------------------ |
| POST    | `/api/articles`              | 게시글 생성        |
| GET     | `/api/articles`              | 목록 조회 (Keyset) |
| GET     | `/api/articles/{id}`         | 단건 조회          |
| PUT     | `/api/articles/{id}`         | 게시글 수정        |
| DELETE  | `/api/articles/{id}`         | 게시글 삭제        |
| POST    | `/api/articles/{id}/publish` | 게시글 발행        |
| **GET** | **`/api/articles/{id}/pdf`** | **PDF 다운로드**   |
| GET     | `/api/articles/pdf/status`   | PDF 서비스 상태    |

---

## 📄 라이선스

**완전 무료 라이선스 스택**

| 기술         | 라이선스   |
| ------------ | ---------- |
| CKEditor 5   | GPL        |
| Playwright   | Apache 2.0 |
| Spring Boot  | Apache 2.0 |
| Vue.js       | MIT        |
| Tailwind CSS | MIT        |

---
