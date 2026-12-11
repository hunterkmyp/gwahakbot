@echo off
chcp 65001 >nul
REM 서버 PC 의 8787 번(중계 서버)만 인터넷에 HTTPS 로 연다. Ollama(11434)는 열지 않는다.
REM --bg 로 켜 두면 PC 를 다시 켜도 유지된다.
tailscale funnel --bg --https=443 8787
echo.
tailscale funnel status
echo.
echo 위에 보이는 https://....ts.net 주소를 메인 PC 의 local.properties(labbean.ask.url)에 넣습니다.
pause
