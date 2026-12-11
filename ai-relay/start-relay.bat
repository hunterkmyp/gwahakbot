@echo off
chcp 65001 >nul
title 실험콩 질문 중계 서버
cd /d "%~dp0"
where node >nul 2>nul
if errorlevel 1 (
  echo [오류] Node.js 를 찾지 못했습니다. Node.js LTS 가 설치되어 있는지 확인하세요.
  pause
  exit /b 1
)
echo 이 창을 닫으면 서버가 꺼집니다.
node src\server.mjs
echo.
echo 서버가 멈췄습니다.
pause
