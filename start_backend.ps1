Write-Host "=====================================================================" -ForegroundColor Cyan
Write-Host "Starting Apothecary Express Spring Boot Microservices" -ForegroundColor Cyan
Write-Host "=====================================================================" -ForegroundColor Cyan

$baseDir = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "[1/5] Starting Eureka Discovery Server (Port 8761)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\eureka-server`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "Waiting 12 seconds for Eureka to spin up..." -ForegroundColor Gray
Start-Sleep -Seconds 12

Write-Host "[2/5] Starting User Service (Port 8081)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\user-service`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "[3/5] Starting Medicine Service (Port 8082)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\medicine-service`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "[4/5] Starting Order Service (Port 8083)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\order-service`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "Waiting 10 seconds before starting API Gateway..." -ForegroundColor Gray
Start-Sleep -Seconds 10

Write-Host "[5/5] Starting Spring Cloud API Gateway (Port 8080)..." -ForegroundColor Yellow
Start-Process cmd -ArgumentList "/k cd /d `"$baseDir\api-gateway`" && mvn spring-boot:run" -WindowStyle Normal

Write-Host "=====================================================================" -ForegroundColor Green
Write-Host "All 5 Spring Boot Microservices launched in separate console windows!" -ForegroundColor Green
Write-Host "- Eureka Dashboard: http://localhost:8761" -ForegroundColor Cyan
Write-Host "- API Gateway:      http://localhost:8080" -ForegroundColor Cyan
Write-Host "- React Frontend:   http://localhost:5173" -ForegroundColor Cyan
Write-Host "=====================================================================" -ForegroundColor Green
