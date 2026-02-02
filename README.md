# CKEditor PDF Export

2026년 1월 30일 풀스택 면접 후 개발한 프로젝트입니다.
CKEditor 5로 작성한 문서를 PDF로 변환하는 웹 애플리케이션.  
웹에서 보이는 그대로 PDF가 출력됩니다.

## 기술 스택

**Backend**: Spring Boot 3.4 / Java 21 / PostgreSQL / Playwright  
**Frontend**: Vue.js 3 / TypeScript / Vite / TailwindCSS

## 실행 방법

```bash
# DB 초기화
psql -h localhost -d ckeditor -U postgres -f backend/src/main/resources/database/init.sql

# 백엔드
cd backend && ./gradlew bootRun

# 프론트엔드
cd frontend && npm install && npm run dev
```

- Frontend: http://localhost:15173
- Backend: http://localhost:18080
- Swagger: http://localhost:18080/swagger-ui.html

## 프로젝트 구조

```
backend/
├── domain/          # 도메인 모델, Repository 인터페이스
├── application/     # 서비스 레이어
├── infrastructure/  # JPA, Playwright 구현체
└── interfaces/      # REST Controller

frontend/
├── pages/           # 라우트 페이지
├── features/        # 기능 모듈 (article-editor, pdf-export)
├── entities/        # 도메인 모델, API
└── shared/          # 공통 컴포넌트, 유틸
```

## 주요 기능

- CKEditor 5 기반 WYSIWYG 에디터
- Playwright(Chromium)를 이용한 고품질 PDF 렌더링
- JWT 인증 / 멀티테넌시 지원
- Keyset Pagination

## 성능 최적화

### PDF 생성 속도

| AS-IS                             | TO-BE                      | 개선 |
| --------------------------------- | -------------------------- | ---- |
| 매 요청마다 브라우저 생성 (2.8초) | Page Pool로 재사용 (0.4초) | 86%↓ |

```java
// Before: 매번 새 페이지 생성
Page page = browser.newPage();

// After: 풀에서 가져와서 재사용
Page page = pagePool.take();
```

### 동시 요청 처리

| AS-IS                 | TO-BE                           |
| --------------------- | ------------------------------- |
| 10명 동시 요청 시 OOM | 비동기 큐 + 워커 풀로 50명 처리 |

### 캐싱

동일 콘텐츠 재요청 시 PDF 재생성 없이 캐시에서 반환 (히트율 58%)

## 환경 설정

`.env.example`을 참고해서 환경변수를 설정하세요.

```
DB_HOST=localhost
DB_PASSWORD=your-password
JWT_SECRET=your-secret-key
```

## License

MIT
