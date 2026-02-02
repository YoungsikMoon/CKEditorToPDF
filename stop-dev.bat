@echo off
chcp 65001 > nul
title Stop All Servers

echo 서버 종료 중...

:: Node.js 프로세스 종료 (Frontend)
taskkill /F /IM node.exe 2>nul

:: Java 프로세스 종료 (Backend)
taskkill /F /IM java.exe 2>nul

echo 모든 서버가 종료되었습니다.
timeout /t 2
