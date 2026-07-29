@echo off
echo ============================================
echo   q-ai-agent Local Dev Starter
echo ============================================
echo.

echo [1/2] Starting backend (port 8123)...
start "q-ai-agent-backend" cmd /k "cd /d %~dp0 && call start-backend.bat"

echo [2/2] Starting frontend (port 3000)...
start "q-ai-agent-frontend" cmd /k "cd /d %~dp0q-ai-agent-frontend\gaokao-ai-assistant && npm run dev:h5"

timeout /t 10 /nobreak >nul

echo Opening browser at http://localhost:3000
start http://localhost:3000

echo.
echo Backend window title: q-ai-agent-backend
echo Frontend window title: q-ai-agent-frontend
echo Close those windows to stop the servers.
echo.
pause
