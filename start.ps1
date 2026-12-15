#startar och öppnar alla tjänster i varsitt fönster
$root = $PSScriptRoot
foreach ($svc in "User-Service", "transaction-service", "game-service") {
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\$svc'; .\mvnw.cmd spring-boot:run"
}