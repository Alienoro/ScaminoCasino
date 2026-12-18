# start.ps1
# Starts Postgres (Docker) and then all services, each in its own window.
# Run from the project root:  .\start.ps1

$root = $PSScriptRoot

# Folder names and ports.
$services = @(
    @{ Name = "user-service";        Dir = "User-Service";        Port = 8081 },
    @{ Name = "transaction-service"; Dir = "transaction-service"; Port = 8082 },
    @{ Name = "game-service";        Dir = "game-service";        Port = 8083 }
)

function Wait-ForPort($port, $timeoutSec = 120) {
    $deadline = (Get-Date).AddSeconds($timeoutSec)
    while ((Get-Date) -lt $deadline) {
        try {
            $client = New-Object System.Net.Sockets.TcpClient
            $client.Connect("127.0.0.1", $port)
            $client.Close()
            return $true
        } catch {
            Start-Sleep -Seconds 2
        }
    }
    return $false
}

# 1. Database (Docker)
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "Docker is not installed. Install Docker Desktop and try again." -ForegroundColor Red
    exit 1
}

docker info *> $null
if ($LASTEXITCODE -ne 0) {
    Write-Host "Docker is not running. Start Docker Desktop, wait until it is ready and try again." -ForegroundColor Red
    exit 1
}

Write-Host "Starting the database..." -ForegroundColor Cyan
docker compose -f "$root\docker-compose.yml" up -d --wait
if ($LASTEXITCODE -ne 0) {
    Write-Host "The database could not be started. Check that port 5432 is free." -ForegroundColor Red
    exit 1
}

# 2. Services, user-service first
foreach ($s in $services) {
    $dir = Join-Path $root $s.Dir
    if (-not (Test-Path $dir)) {
        Write-Host "Cannot find the folder $($s.Dir), skipping $($s.Name)." -ForegroundColor Yellow
        continue
    }

    Write-Host "Starting $($s.Name) on port $($s.Port)..." -ForegroundColor Cyan
    $cmd = "`$Host.UI.RawUI.WindowTitle = '$($s.Name)'; Set-Location '$dir'; .\mvnw.cmd spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd

    if (Wait-ForPort $s.Port) {
        Write-Host "$($s.Name) is responding on port $($s.Port)." -ForegroundColor Green
    } else {
        Write-Host "$($s.Name) did not respond within 2 minutes. Check its window for errors." -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Done. Close a window (or press Ctrl+C in it) to stop that service." -ForegroundColor Green
Write-Host "Stop the database with:  docker compose down"