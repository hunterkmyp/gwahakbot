@echo off
chcp 65001 >nul
REM Ollama 가 질문을 한 번에 하나씩, 모델 하나만 메모리에 두고, 24시간 동안 내리지 않게 한다.
REM 이 파일은 한 번만 실행하면 된다(윈도우 사용자 환경 변수에 저장됨).
setx OLLAMA_NUM_PARALLEL 1
setx OLLAMA_MAX_LOADED_MODELS 1
setx OLLAMA_KEEP_ALIVE 24h
echo.
echo 저장했습니다. 작업 표시줄 오른쪽 아래 Ollama 아이콘을 눌러 Quit 한 뒤
echo 시작 메뉴에서 Ollama 를 다시 실행해야 적용됩니다.
pause
