@echo off
chcp 65001 > nul
title CKEditor PDF - 서버 실행

echo ===============================================
echo   CKEditor PDF Export 서버
echo ===============================================
echo.

:: 현재 IP 확인 (기본 게이트웨이를 통해 실제 네트워크 IP 감지)
for /f "tokens=4" %%a in ('route print ^| findstr /r "0.0.0.0.*0.0.0.0"') do (
    set IP=%%a
    goto :ip_found
)
:ip_found

set BACKEND_PORT=18080
set FRONTEND_PORT=15173

echo [i] 서버 IP: %IP%
echo [i] 백엔드 포트: %BACKEND_PORT%
echo [i] 프론트엔드 포트: %FRONTEND_PORT%
echo.

:: 방화벽 설정
echo [*] 방화벽 설정 중...
netsh advfirewall firewall delete rule name="CKEditor Backend" > nul 2>&1
netsh advfirewall firewall add rule name="CKEditor Backend" dir=in action=allow protocol=tcp localport=%BACKEND_PORT% > nul
netsh advfirewall firewall delete rule name="CKEditor Frontend" > nul 2>&1
netsh advfirewall firewall add rule name="CKEditor Frontend" dir=in action=allow protocol=tcp localport=%FRONTEND_PORT% > nul
echo [✓] 방화벽 포트 열림
echo.

:: JAR 파일 찾기
cd /d "%~dp0backend"
for /f "delims=" %%f in ('dir /b *.jar 2^>nul') do set JAR_FILE=%%f

if "%JAR_FILE%"=="" (
    echo [X] JAR 파일을 찾을 수 없습니다!
    pause
    exit /b 1
)

:: 백엔드 실행
echo [*] 백엔드 서버 시작 중...
start "CKEditor Backend" cmd /k "java -jar %JAR_FILE%"
echo [✓] 백엔드 시작됨
echo.

:: 프론트엔드 실행 (serve 사용)
echo [*] 프론트엔드 서버 시작 중...
cd /d "%~dp0frontend\dist"
start "CKEditor Frontend" cmd /k "npx serve -s . -l %FRONTEND_PORT%"
echo [✓] 프론트엔드 시작됨
echo.

echo ===============================================
echo   서버 실행 완료!
echo ===============================================
echo.
echo   접속 주소: http://%IP%
echo   Swagger:   http://%IP%:%BACKEND_PORT%/swagger-ui.html
echo.
echo   [!] 서버 종료: 열린 터미널 창 닫기
echo.
pause
