# ============================================
#   q-ai-agent 一键启动脚本 (PowerShell)
#   自动启动后端 + 前端 + 打开浏览器
# ============================================

$ProjectRoot = $PSScriptRoot

# 强制指定 Java 21（避免系统 JAVA_HOME 指向 JDK 8 导致编译失败）
$env:JAVA_HOME = "D:\java ruanjian\jdk-21.0.2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  q-ai-agent Local Dev Starter"              -ForegroundColor Cyan
Write-Host "  JAVA_HOME = $env:JAVA_HOME"                 -ForegroundColor Gray
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# 1. 启动后端
Write-Host "[1/2] 启动后端 (端口 8123)..." -ForegroundColor Yellow
$backendProcess = Start-Process -WindowStyle Minimized -FilePath "cmd.exe" `
    -ArgumentList "/c cd /d `"$ProjectRoot`" && mvnw.cmd spring-boot:run -DskipTests" `
    -PassThru
Write-Host "  后端 PID: $($backendProcess.Id)" -ForegroundColor Gray

Start-Sleep -Seconds 10

# 2. 启动前端
Write-Host "[2/2] 启动前端 (端口 3000)..." -ForegroundColor Yellow
$frontendDir = "$ProjectRoot\q-ai-agent-frontend\gaokao-ai-assistant"
$frontendProcess = Start-Process -WindowStyle Minimized -FilePath "cmd.exe" `
    -ArgumentList "/c cd /d `"$frontendDir`" && npm run dev:h5" `
    -PassThru
Write-Host "  前端 PID: $($frontendProcess.Id)" -ForegroundColor Gray

Start-Sleep -Seconds 5

# 3. 打开浏览器
Write-Host ""
Write-Host "打开浏览器 http://localhost:3000" -ForegroundColor Green
Start-Process "http://localhost:3000"

Write-Host ""
Write-Host "提示：关闭本窗口即可停止所有服务" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
pause
