@echo off
chcp 65001 >nul
schtasks /delete /tn "LabBeanRelay" /f
pause
