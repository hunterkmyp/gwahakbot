@echo off
chcp 65001 >nul
REM 윈도우에 로그인하면 중계 서버 창이 작게 자동으로 뜨게 한다.
schtasks /create /tn "LabBeanRelay" /tr "cmd /c start \"LabBean\" /min \"%~dp0start-relay.bat\"" /sc onlogon /f
echo.
echo 등록했습니다. 끄려면 autostart-off.bat 를 실행하세요.
pause
