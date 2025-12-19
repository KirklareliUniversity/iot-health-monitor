@echo off
set "JAVA_HOME=C:\Program Files\Microsoft\jdk-17.0.17.10-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo Compiling...
if not exist "bin" mkdir bin
"%JAVA_HOME%\bin\javac" -d bin src/com/iot/*.java

if %errorlevel% neq 0 (
    echo Compilation Failed!
    pause
    exit /b %errorlevel%
)

echo Starting Server...
echo Access the dashboard at http://localhost:8080/index.html
"%JAVA_HOME%\bin\java" -cp bin com.iot.SimpleHttpServer
