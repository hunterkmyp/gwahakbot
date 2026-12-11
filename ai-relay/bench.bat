@echo off
chcp 65001 >nul
cd /d "%~dp0"
REM 학년별 질문 5개로 Gemma 답 속도를 잰다(중계 서버는 꺼져 있어도 된다).
node tools\bench.mjs
pause
