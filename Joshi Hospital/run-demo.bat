@echo off
REM Run Spring Boot JAR with DB credentials from application.properties
REM Wait for MySQL service to be running
:waitForMySQL
sc query MySQL | find "RUNNING" >nul
if errorlevel 1 (
	timeout /t 5 >nul
	goto waitForMySQL
)
set DB_USER=root
set DB_PASS=Hvj@437201
set SERVER_PORT=8080
start java -jar ./demo-0.0.1-SNAPSHOT.jar --spring.datasource.username=%DB_USER% --spring.datasource.password=%DB_PASS% --server.port=%SERVER_PORT%
