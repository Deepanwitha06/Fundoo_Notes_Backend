# ==============================================================================
# Fundoo Notes - Local Infrastructure & Application Startup Script
# Author: Deepanwitha
# Loads environment variables from .env (if present) and starts required services.
# ==============================================================================

$envFilePath = Join-Path $PSScriptRoot ".env"
if (Test-Path $envFilePath) {
    Get-Content $envFilePath | ForEach-Object {
        $trimmedLine = $_.Trim()
        if ($trimmedLine -and -not $trimmedLine.StartsWith("#") -and $trimmedLine.Contains("=")) {
            $parts = $trimmedLine.Split("=", 2)
            $key = $parts[0].Trim()
            $value = $parts[1].Trim()
            if ($key) {
                [Environment]::SetEnvironmentVariable($key, $value, "Process")
            }
        }
    }
}

Write-Host ">>> Checking MySQL service..." -ForegroundColor Cyan
$mysqlService = Get-Service -Name "MySQL80" -ErrorAction SilentlyContinue
if ($mysqlService -and $mysqlService.Status -ne "Running") {
    Start-Service -Name "MySQL80"
}
Write-Host "MySQL check completed (expected on port 3306)." -ForegroundColor Green

Write-Host ">>> Checking Redis service..." -ForegroundColor Cyan
$redisService = Get-Service -Name "Redis" -ErrorAction SilentlyContinue
if ($redisService -and $redisService.Status -ne "Running") {
    Start-Service -Name "Redis"
}
Write-Host "Redis check completed (expected on port 6379)." -ForegroundColor Green

if ($env:ERLANG_HOME -and (Test-Path "$env:ERLANG_HOME\bin\epmd.exe")) {
    Write-Host ">>> Checking Erlang Port Mapper Daemon (epmd)..." -ForegroundColor Cyan
    if (-not (Get-Process -Name "epmd" -ErrorAction SilentlyContinue)) {
        Start-Process -FilePath "$env:ERLANG_HOME\bin\epmd.exe" -ArgumentList "-address 127.0.0.1 -relaxed_command_check" -WindowStyle Hidden
        Start-Sleep -Seconds 1
    }
}

if ($env:RABBITMQ_HOME -and (Test-Path "$env:RABBITMQ_HOME\sbin\rabbitmq-server.bat")) {
    Write-Host ">>> Checking RabbitMQ Server..." -ForegroundColor Cyan
    $rabbitRunning = Test-NetConnection -ComputerName localhost -Port 5672 -InformationLevel Quiet -WarningAction SilentlyContinue
    if (-not $rabbitRunning) {
        $env:RABBITMQ_NODENAME = "rabbit@$env:COMPUTERNAME"
        Start-Process -FilePath "$env:RABBITMQ_HOME\sbin\rabbitmq-server.bat" -ArgumentList "-detached" -WindowStyle Hidden
        Start-Sleep -Seconds 10
    }
    Write-Host "RabbitMQ check completed (expected on port 5672)." -ForegroundColor Green
}

if ($env:ACTIVEMQ_HOME -and (Test-Path "$env:ACTIVEMQ_HOME\bin\activemq.bat")) {
    Write-Host ">>> Checking Apache ActiveMQ..." -ForegroundColor Cyan
    $activemqRunning = Test-NetConnection -ComputerName localhost -Port 61616 -InformationLevel Quiet -WarningAction SilentlyContinue
    if (-not $activemqRunning) {
        Start-Process -FilePath "$env:ACTIVEMQ_HOME\bin\activemq.bat" -ArgumentList "start" -WindowStyle Hidden
        Start-Sleep -Seconds 8
    }
    Write-Host "ActiveMQ check completed (expected on port 61616)." -ForegroundColor Green
}

Write-Host ">>> Starting Fundoo Notes Spring Boot App (Port $($env:SERVER_PORT ?? 8082))..." -ForegroundColor Cyan
if (Test-Path "$PSScriptRoot\.mail_credentials.ps1") {
    . "$PSScriptRoot\.mail_credentials.ps1"
}

$serverPort = if ($env:SERVER_PORT) { [int]$env:SERVER_PORT } else { 8082 }
$appRunning = Test-NetConnection -ComputerName localhost -Port $serverPort -InformationLevel Quiet -WarningAction SilentlyContinue
if (-not $appRunning) {
    $javaExecutable = if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
        "$env:JAVA_HOME\bin\java.exe"
    } else {
        "java"
    }
    Start-Process -FilePath $javaExecutable -ArgumentList "-jar target\fundoo-notes-0.0.1-SNAPSHOT.jar"
    Write-Host "Application launched on port $serverPort." -ForegroundColor Green
} else {
    Write-Host "Application is already running on port $serverPort." -ForegroundColor Green
}
