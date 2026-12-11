@echo off
chcp 65001 >nul
cd /d "%~dp0"
REM 사용 예) test-ask.bat "무지개는 왜 생겨?" K
REM         test-ask.bat "무지개는 왜 생겨?" K https://이름.tailnet.ts.net
if "%~1"=="" (
  node tools\try-ask.mjs "하늘은 왜 파래요?" E34
) else (
  node tools\try-ask.mjs %*
)
pause
