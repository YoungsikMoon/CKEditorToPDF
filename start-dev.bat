@echo off
chcp 65001 > nul
title CKEditor PDF - Backend & Frontend

echo ========================================
echo   CKEditor PDF Export - 개발 서버 시작
echo ========================================
echo.

:: Backend 실행 (새 창에서)
echo [1/2] Backend 서버 시작 (port 18080)...
start "Backend - Spring Boot" cmd /k "cd /d %~dp0backend && gradlew bootRun"

:: 3초 대기
timeout /t 3 /nobreak > nul

:: Frontend 실행 (새 창에서)
echo [2/2] Frontend 서버 시작 (port 15173)...
start "Frontend - Vite" cmd /k "cd /d %~dp0frontend && npm run dev"

echo.
echo ========================================
echo   서버 시작 완료!
echo ========================================
echo.
echo   Backend:  http://localhost:18080
echo   Frontend: http://localhost:15173
echo   Swagger:  http://localhost:18080/swagger-ui.html
echo.
echo   [이 창은 자동으로 닫힙니다...]
timeout /t 5
