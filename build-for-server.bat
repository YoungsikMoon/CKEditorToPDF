@echo off
chcp 65001 > nul
title CKEditor PDF - 운영 서버용 빌드

echo ===============================================
echo   CKEditor PDF Export 운영 빌드
echo ===============================================
echo.

:: 서버 IP 및 포트 입력
set /p SERVER_IP="운영 서버 IP를 입력하세요 (예: 175.123.123.123): "
set /p BACKEND_PORT="백엔드 포트를 입력하세요 (기본: 18080): "
if "%BACKEND_PORT%"=="" set BACKEND_PORT=18080

echo.
echo [i] API URL: http://%SERVER_IP%:%BACKEND_PORT%/api
echo.

:: 프론트엔드 빌드 (production 모드)
echo [*] 프론트엔드 빌드 중...
cd /d "%~dp0frontend"
set VITE_API_BASE_URL=http://%SERVER_IP%:%BACKEND_PORT%/api
call npm run build
if errorlevel 1 (
    echo [X] 프론트엔드 빌드 실패!
    pause
    exit /b 1
)
echo [✓] 프론트엔드 빌드 완료: frontend\dist
echo.

:: 백엔드 빌드
echo [*] 백엔드 빌드 중...
cd /d "%~dp0backend"
call .\gradlew build -x test
if errorlevel 1 (
    echo [X] 백엔드 빌드 실패!
    pause
    exit /b 1
)

:: JAR 파일 찾기
for /f "delims=" %%f in ('dir /b build\libs\*.jar 2^>nul ^| findstr /v "plain"') do set JAR_FILE=%%f
echo [✓] 백엔드 빌드 완료: backend\build\libs\%JAR_FILE%
echo.

:: 배포 폴더 생성
echo [*] 배포 폴더 생성 중...
cd /d "%~dp0"
if exist "deploy_output" rmdir /s /q "deploy_output"
mkdir "deploy_output"
mkdir "deploy_output\frontend"
mkdir "deploy_output\backend"

:: 파일 복사
xcopy /E /I "frontend\dist" "deploy_output\frontend\dist" > nul
copy "backend\build\libs\%JAR_FILE%" "deploy_output\backend\" > nul
copy "run-server.bat" "deploy_output\" > nul 2>&1

echo [✓] 배포 폴더 생성 완료: deploy_output
echo.

echo ===============================================
echo   빌드 완료!
echo ===============================================
echo.
echo   배포 폴더: %~dp0deploy_output
echo.
echo   서버에 복사할 파일:
echo     - deploy_output\frontend\dist (정적 파일)
echo     - deploy_output\backend\%JAR_FILE%
echo     - deploy_output\run-server.bat (실행 스크립트)
echo.
echo   서버에서 run-server.bat 실행하면 됩니다!
echo.
pause
