# 从 .env 加载环境变量并启动后端（支持真实 LLM）
$ErrorActionPreference = "Stop"

$envFile = Join-Path $PSScriptRoot ".env"
if (-not (Test-Path $envFile)) {
    Write-Host "未找到 .env 文件。请先复制 .env.example 为 .env 并填入 OPENAI_API_KEY" -ForegroundColor Yellow
    Write-Host "  copy .env.example .env" -ForegroundColor Cyan
    exit 1
}

Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()
    if ($line -and -not $line.StartsWith("#") -and $line -match "^([^=]+)=(.*)$") {
        $name = $matches[1].Trim()
        $value = $matches[2].Trim()
        Set-Item -Path "Env:$name" -Value $value
    }
}

if ($env:JAVA_HOME -match '"') {
    $env:JAVA_HOME = $env:JAVA_HOME.Trim('"')
}
if (-not $env:JAVA_HOME) {
    $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
}

Write-Host "AI_MOCK_ENABLED = $env:AI_MOCK_ENABLED" -ForegroundColor Green
if ($env:AI_MOCK_ENABLED -eq "false") {
    if (-not $env:OPENAI_API_KEY -or $env:OPENAI_API_KEY -like "*替换成*") {
        Write-Host "警告: OPENAI_API_KEY 未配置，真实 LLM 调用会失败并降级为 Mock" -ForegroundColor Yellow
    } else {
        Write-Host "已加载 API Key，将调用: $env:OPENAI_BASE_URL ($env:OPENAI_MODEL)" -ForegroundColor Green
    }
} else {
    Write-Host "当前为 Mock 模式（不调用外部 API）" -ForegroundColor Cyan
}

Set-Location $PSScriptRoot
.\mvnw.cmd spring-boot:run
