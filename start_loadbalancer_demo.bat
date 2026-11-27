@echo off
TITLE Apothecary Express - Full Microservices & Load Balancer Launcher
echo =====================================================================
echo Starting Apothecary Express Microservices with Load Balancing
echo =====================================================================

echo [1/6] Starting Eureka Discovery Server (Port 8761)...
start "Eureka Server [8761]" cmd /k "cd eureka-server && mvn spring-boot:run"

echo Waiting 12 seconds for Eureka Server initialization...
timeout /t 12 /nobreak > nul

echo [2/6] Starting User Service (Port 8081)...
start "User Service [8081]" cmd /k "cd user-service && mvn spring-boot:run"

echo [3/6] Starting Medicine Service - Instance 1 (Port 8082)...
start "Medicine Service [8082]" cmd /k "cd medicine-service && mvn spring-boot:run"

echo [4/6] Starting Medicine Service - Instance 2 (Port 8084 - Load Balanced)...
start "Medicine Service [8084]" cmd /k "cd medicine-service && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8084"

echo [5/6] Starting Order Service (Port 8083)...
start "Order Service [8083]" cmd /k "cd order-service && mvn spring-boot:run"

echo Waiting 10 seconds before starting API Gateway...
timeout /t 10 /nobreak > nul

echo [6/6] Starting Spring Cloud API Gateway (Port 8080)...
start "API Gateway [8080]" cmd /k "cd api-gateway && mvn spring-boot:run"

echo =====================================================================
echo All 6 Spring Boot Microservice processes are launching!
echo - Eureka Dashboard:        http://localhost:8761
echo - API Gateway:             http://localhost:8080
echo - Medicine Service Inst 1: http://localhost:8082
echo - Medicine Service Inst 2: http://localhost:8084
echo - User Service:            http://localhost:8081
echo - Order Service:           http://localhost:8083
echo =====================================================================
pause
