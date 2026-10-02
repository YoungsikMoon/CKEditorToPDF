# CKEditor to PDF · 웹 문서 편집과 PDF 변환

웹 에디터로 작성한 HTML 문서를 저장하고 PDF로 내보내는 풀스택 프로젝트입니다. Vue 화면과 Spring Boot API를 연결하고, Playwright의 브라우저 렌더링을 PDF 생성에 활용했습니다.

## 구현된 흐름

문서 편집 → API 저장 → PDF 생성 요청 → 작업 상태 확인 → 결과 다운로드로 이어집니다. 인증·회사·사용자·문서 도메인과 함께 PDF 생성 로직, 작업 큐, 캐시를 분리한 구성을 살펴볼 수 있습니다.

**기술:** Java 21, Spring Boot 3.4.2, JPA, PostgreSQL, Playwright Java / Vue 3, TypeScript, Vite, CKEditor 5, Tailwind CSS

## 코드를 읽는 순서

| 관심 영역 | 위치 |
| --- | --- |
| 편집 화면 | [article-editor](frontend/src/features/article-editor) |
| PDF 요청·다운로드 UI | [pdf-export](frontend/src/features/pdf-export) |
| 비동기 PDF API | [PdfAsyncController](backend/src/main/java/com/moon0sik/ckeditor/interfaces/rest/PdfAsyncController.java) |
| 작업 처리 | [PdfWorkerService](backend/src/main/java/com/moon0sik/ckeditor/infrastructure/pdf/PdfWorkerService.java) |
| HTML 렌더링·PDF 생성 | [PlaywrightPdfGenerator](backend/src/main/java/com/moon0sik/ckeditor/infrastructure/pdf/PlaywrightPdfGenerator.java) |
| 설정·스키마 | [application.yml](backend/src/main/resources/application.yml), [database](backend/src/main/resources/database) |

브라우저와 페이지를 재사용하고 캐시를 두어 반복 생성 비용을 줄이는 구조를 시도했습니다. 다만 페이지 풀이 비었을 때 추가 페이지를 생성하므로 풀 크기를 곧바로 최대 동시 처리량으로 해석할 수 없습니다. 저장소에 재현 가능한 부하 측정 결과가 없어 특정 처리 시간·동시 사용자 수·개선율을 성능 보장으로 제시하지 않습니다.

## 개발 환경 준비

1. JDK 21, Gradle, PostgreSQL, 프런트엔드 의존성이 요구하는 Node.js를 준비합니다. 저장소의 Gradle wrapper 배포 파일 구성이 완전하지 않을 경우 설치된 Gradle을 사용합니다.
2. [환경변수 예시](.env.example)와 `application.yml`을 확인하고 DB 연결·JWT 키를 실행 프로세스에 설정합니다. `.env` 파일을 만드는 것만으로 Spring이 자동으로 읽지는 않습니다.
3. [SQL 파일](backend/src/main/resources/database)을 확인해 개발 DB 스키마를 준비합니다. 기본 JPA 설정은 `ddl-auto=none`입니다.
4. Playwright Java 버전에 맞는 Chromium 실행 환경을 설치합니다. PDF 렌더링에는 사용할 글꼴과 정적 자산도 필요합니다.

```sh
# backend 디렉터리
gradle bootRun

# 별도 터미널의 frontend 디렉터리
npm ci
npm run dev
```

프런트엔드 환경변수는 [frontend/.env.example](frontend/.env.example)을 참고하세요. 포트와 API 주소는 실행 환경에 맞춰 확인합니다.

## 검증과 현재 범위

프런트엔드에는 `npm run typecheck`, `npm run build` 명령이 있습니다. 이는 타입·빌드 검사이며 실제 PDF 품질이나 부하 검증을 대신하지 않습니다. 글꼴·인쇄 CSS·외부 이미지에 따라 편집 화면과 PDF 결과가 달라질 수 있습니다. 운영 적용 전 동시 렌더링, 실패 작업 처리, 인증·회사별 데이터 접근을 별도로 검증해야 합니다.

프로젝트 라이선스는 [LICENSE](LICENSE)를 따릅니다. CKEditor와 외부 구성요소에는 각각의 라이선스가 적용됩니다.
