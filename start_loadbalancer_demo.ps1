Write-Host "=====================================================================" -ForegroundColor Cyan
Write-Host "Starting Apothecary Express Microservices with Load Balancing" -ForegroundColor Cyan
Write-Host "=====================================================================" -ForegroundColor Cyan

$baseDir = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "[1/6] Starting Eureka Discovery Server (Port 8761)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\eureka-server`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "Waiting 12 seconds for Eureka to initialize..." -ForegroundColor Gray
Start-Sleep -Seconds 12

Write-Host "[2/6] Starting User Service (Port 8081)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\user-service`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "[3/6] Starting Medicine Service - Instance 1 (Port 8082)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\medicine-service`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "[4/6] Starting Medicine Service - Instance 2 (Port 8084 - Load Balanced)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\medicine-service`" && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8084" -WindowStyle Normal

Write-Host "[5/6] Starting Order Service (Port 8083)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\order-service`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "Waiting 10 seconds before starting API Gateway..." -ForegroundColor Gray
Start-Sleep -Seconds 10

Write-Host "[6/6] Starting Spring Cloud API Gateway (Port 8080)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\api-gateway`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "=====================================================================" -ForegroundColor Green
Write-Host "All 6 processes launched in separate windows!" -ForegroundColor Green
Write-Host "- Eureka Dashboard:        http://localhost:8761" -ForegroundColor Cyan
Write-Host "- API Gateway:             http://localhost:8080" -ForegroundColor Cyan
Write-Host "- Medicine Service Inst 1: http://localhost:8082" -ForegroundColor Cyan
Write-Host "- Medicine Service Inst 2: http://localhost:8084" -ForegroundColor Cyan
Write-Host "- User Service:            http://localhost:8081" -ForegroundColor Cyan
Write-Host "- Order Service:           http://localhost:8083" -ForegroundColor Cyan
Write-Host "=====================================================================" -ForegroundColor Green
