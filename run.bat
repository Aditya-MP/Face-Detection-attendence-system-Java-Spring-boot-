@echo off
echo Starting Face Recognition Attendance System...
echo.

echo Cleaning and compiling project...
call "%~dp0apache-maven-3.9.6\bin\mvn.cmd" clean compile

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Starting Spring Boot application...
    call "%~dp0apache-maven-3.9.6\bin\mvn.cmd" spring-boot:run
) else (
    echo Build failed!
    pause
    exit /b 1
)