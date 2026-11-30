$ErrorActionPreference = "Stop"

$services = @(
    "api-gateway",
    "bff-service",
    "identity-service",
    "inventory-service",
    "order-service"
)

$root = $PSScriptRoot

# 1. Verificar e parar containers existentes
Write-Host "`n===== CHECKING DOCKER =====" -ForegroundColor Cyan

docker compose ps --quiet

if ($LASTEXITCODE -ne 0) {
    throw "Falha ao verificar containers Docker"
}

$runningContainers = docker compose ps --quiet

if ($runningContainers) {
    Write-Host "Containers em execução. Parando ambiente..." -ForegroundColor Yellow

    docker compose down

    if ($LASTEXITCODE -ne 0) {
        throw "Falha ao parar os containers"
    }
}
else {
    Write-Host "Nenhum container em execução." -ForegroundColor Green
}

# 2. Compilar os cinco serviços
foreach ($service in $services) {

    Write-Host "`n===== BUILDING $service =====" -ForegroundColor Cyan

    $servicePath = Join-Path $root "services/$service"

    Push-Location $servicePath

    try {
        mvn clean package -DskipTests

        if ($LASTEXITCODE -ne 0) {
            throw "Falha ao compilar $service"
        }

        Write-Host "BUILD OK: $service" -ForegroundColor Green
    }
    finally {
        Pop-Location
    }
}

# 3. Construir as imagens Docker
Write-Host "`n===== BUILDING DOCKER IMAGES =====" -ForegroundColor Cyan

docker compose build

if ($LASTEXITCODE -ne 0) {
    throw "Falha ao construir as imagens Docker"
}

# 4. Subir os containers
Write-Host "`n===== STARTING CONTAINERS =====" -ForegroundColor Cyan

docker compose up -d

if ($LASTEXITCODE -ne 0) {
    throw "Falha ao iniciar os containers"
}

# 5. Exibir status
Write-Host "`n===== CONTAINER STATUS =====" -ForegroundColor Cyan

docker compose ps

Write-Host "`nAmbiente iniciado!" -ForegroundColor Green
