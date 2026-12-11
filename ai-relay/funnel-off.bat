@echo off
chcp 65001 >nul
REM 인터넷 공개를 끈다. 앱의 질문하기는 '연결할 수 없어요'로 바뀐다.
tailscale funnel --https=443 off
tailscale funnel status
pause
