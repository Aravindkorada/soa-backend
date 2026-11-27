@echo off
TITLE Apothecary Express - Backend Launcher
echo =====================================================================
echo Starting Apothecary Express Spring Boot Microservices
echo =====================================================================

echo [1/5] Starting Eureka Discovery Server (Port 8761)...
start "Eureka Server [8761]" cmd /k "cd eureka-server && mvn spring-boot:run"

echo Waiting 12 seconds for Eureka Server initialization...
timeout /t 12 /nobreak > nul

echo [2/5] Starting User Service (Port 8081)...
start "User Service [8081]" cmd /k "cd user-service && mvn spring-boot:run"

echo [3/5] Starting Medicine Service (Port 8082)...
start "Medicine Service [8082]" cmd /k "cd medicine-service && mvn spring-boot:run"

echo [4/5] Starting Order Service (Port 8083)...
start "Order Service [8083]" cmd /k "cd order-service && mvn spring-boot:run"

echo Waiting 10 seconds before starting API Gateway...
timeout /t 10 /nobreak > nul

echo [5/5] Starting API Gateway (Port 8080)...
start "API Gateway [8080]" cmd /k "cd api-gateway && mvn spring-boot:run"

echo =====================================================================
echo All 5 Spring Boot Microservices are launching in separate windows!
echo - Eureka Dashboard: http://localhost:8761
echo - API Gateway:      http://localhost:8080
echo - React Frontend:   http://localhost:5173
echo =====================================================================
pause
