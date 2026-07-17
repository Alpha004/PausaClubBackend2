# register-connector.ps1
# Registra el conector Outbox en Debezium Connect
# Resuelve variables ${VAR} del .env antes de enviar el JSON
# Uso: .\register-connector.ps1

$DEBEZIUM_URL = "http://localhost:8083"
$ENV_FILE = Resolve-Path "$PSScriptRoot\..\.env"
$CONNECTOR_JSON_PATH = "$PSScriptRoot\connectors\outbox-connector.json"

Write-Host "Leyendo variables de entorno desde: $ENV_FILE" -ForegroundColor Yellow

$envVars = @{}
foreach ($line in (Get-Content $ENV_FILE)) {
    $line = $line.Trim()
    if ($line -match '^[^#][^=]+=') {
        $key, $value = $line -split '=', 2
        $envVars[$key.Trim()] = $value.Trim()
    }
}

Write-Host "Variables cargadas: $($envVars.Keys -join ', ')" -ForegroundColor Gray

$json = Get-Content -Raw -Path $CONNECTOR_JSON_PATH

foreach ($key in $envVars.Keys) {
    $placeholder = "`${$key}"
    if ($json -match [regex]::Escape($placeholder)) {
        $json = $json.Replace($placeholder, $envVars[$key])
        Write-Host "  Resuelto: $placeholder -> $($envVars[$key].Substring(0, [Math]::Min(8, $envVars[$key].Length)))..." -ForegroundColor Gray
    }
}

Write-Host ""
Write-Host "Esperando a que Debezium Connect este listo..." -ForegroundColor Yellow
$maxRetries = 30
$retryCount = 0

while ($retryCount -lt $maxRetries) {
    try {
        $response = Invoke-RestMethod -Uri "$DEBEZIUM_URL/connectors" -Method GET -ErrorAction Stop
        Write-Host "Debezium Connect esta listo!" -ForegroundColor Green
        break
    }
    catch {
        $retryCount++
        Write-Host "Intento $retryCount/$maxRetries - Esperando 5 segundos..." -ForegroundColor Gray
        Start-Sleep -Seconds 5
    }
}

if ($retryCount -eq $maxRetries) {
    Write-Host "ERROR: Debezium Connect no esta disponible despues de $maxRetries intentos" -ForegroundColor Red
    exit 1
}

$connectorConfig = $json | ConvertFrom-Json
Write-Host ""
Write-Host "Registrando conector: $($connectorConfig.name)..." -ForegroundColor Yellow

try {
    $body = $connectorConfig | ConvertTo-Json -Depth 10
    $result = Invoke-RestMethod -Uri "$DEBEZIUM_URL/connectors" -Method POST -Body $body -ContentType "application/json" -ErrorAction Stop
    Write-Host "Conector registrado exitosamente!" -ForegroundColor Green
    Write-Host "Nombre: $($result.name)" -ForegroundColor Cyan
    Write-Host "Estado: $($result.status.state)" -ForegroundColor Cyan
}
catch {
    Write-Host "ERROR al registrar conector: $_" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Verificando estado del conector..." -ForegroundColor Yellow
Start-Sleep -Seconds 3

try {
    $status = Invoke-RestMethod -Uri "$DEBEZIUM_URL/connectors/$($connectorConfig.name)/status" -Method GET -ErrorAction Stop
    Write-Host "Estado: $($status.connector.state)" -ForegroundColor $(if ($status.connector.state -eq "RUNNING") { "Green" } else { "Red" })
    Write-Host "Tareas:" -ForegroundColor Cyan
    foreach ($task in $status.tasks) {
        Write-Host "  - Task $($task.id): $($task.state)" -ForegroundColor $(if ($task.state -eq "RUNNING") { "Green" } else { "Red" })
    }
}
catch {
    Write-Host "ERROR al obtener estado: $_" -ForegroundColor Red
}
