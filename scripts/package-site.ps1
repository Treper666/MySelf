$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$distDir = Join-Path $root 'dist'
$backendDir = Join-Path $root 'backend'
$staticDir = Join-Path $backendDir 'src\main\resources\static'

$npm = if (Get-Command npm -ErrorAction SilentlyContinue) {
    'npm'
} elseif (Test-Path -LiteralPath 'C:\nodejs\npm.cmd') {
    'C:\nodejs\npm.cmd'
} else {
    throw '未找到 npm，请先安装 Node.js 或将其加入 PATH。'
}

$mvn = if (Get-Command mvn -ErrorAction SilentlyContinue) {
    'mvn'
} elseif (Test-Path -LiteralPath 'D:\apache-maven-3.9.11\bin\mvn.cmd') {
    'D:\apache-maven-3.9.11\bin\mvn.cmd'
} else {
    throw '未找到 Maven，请先安装 Maven 或将其加入 PATH。'
}

Push-Location $root
try {
    Write-Host '1/3 构建前端...'
    & $npm run build
    if ($LASTEXITCODE -ne 0) {
        throw '前端构建失败'
    }

    Write-Host '2/3 复制前端产物到后端静态目录...'
    if (Test-Path -LiteralPath $staticDir) {
        Remove-Item -LiteralPath $staticDir -Recurse -Force
    }
    New-Item -ItemType Directory -Path $staticDir -Force | Out-Null
    Copy-Item -Path (Join-Path $distDir '*') -Destination $staticDir -Recurse -Force
} finally {
    Pop-Location
}

Push-Location $backendDir
try {
    Write-Host '3/3 打包后端可执行 JAR...'
    & $mvn -q -DskipTests package
    if ($LASTEXITCODE -ne 0) {
        Write-Host '提示：如果后端正在运行，请先停止占用 target\myself-backend-0.1.0.jar 的 Java 进程后重试。' -ForegroundColor Yellow
        throw '后端打包失败'
    }
} finally {
    Pop-Location
}

$jar = Join-Path $backendDir 'target\myself-backend-0.1.0.jar'
Write-Host ''
Write-Host "打包完成：$jar"
Write-Host '启动方式：'
Write-Host "  cd `"$backendDir`""
Write-Host "  java -jar `"$jar`""
Write-Host '一体化访问地址：http://127.0.0.1:8080/'