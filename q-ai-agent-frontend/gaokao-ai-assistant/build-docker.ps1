# 高考AI助手前端 Docker 构建脚本 (PowerShell)
# 确保在正确的目录执行构建

$ErrorActionPreference = "Stop"

Write-Host "========== 构建高考AI助手前端 Docker 镜像 ==========" -ForegroundColor Cyan

# 获取脚本所在目录
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "工作目录: $ScriptDir" -ForegroundColor Green

# 进入项目目录
Set-Location $ScriptDir

# 检查必要文件是否存在
$requiredFiles = @("Dockerfile", "nginx.conf", "package.json")

foreach ($file in $requiredFiles) {
    if (-not (Test-Path $file)) {
        Write-Host "错误: 找不到 $file" -ForegroundColor Red
        exit 1
    }
}

Write-Host "✓ 所有必要文件已找到" -ForegroundColor Green

# 构建 Docker 镜像
$ImageName = if ($args[0]) { $args[0] } else { "gaokao-ai-assistant" }
$ImageTag = if ($args[1]) { $args[1] } else { "latest" }

Write-Host ""
Write-Host "开始构建镜像: $ImageName`:$ImageTag" -ForegroundColor Cyan
docker build -t "$ImageName`:$ImageTag" .

Write-Host ""
Write-Host "========== 构建完成 ==========" -ForegroundColor Cyan
Write-Host "镜像: $ImageName`:$ImageTag" -ForegroundColor Green
docker images "$ImageName`:$ImageTag"
