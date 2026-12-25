@echo off
REM BioTerra Build Script

setlocal enabledelayedexpansion

set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.1-hotspot
set SRC_DIR=src\main\java
set OUT_DIR=build\classes
set LIB_DIR=lib

REM Create output directory
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

REM Download libGDX if not present
if not exist "%LIB_DIR%" (
    echo Downloading libGDX libraries...
    mkdir "%LIB_DIR%"
    REM This is a simplified approach - in production you'd use Maven or Gradle
    echo Note: Please download libGDX manually or use Gradle
)

REM Compile
echo Compiling...
%JAVA_HOME%\bin\javac -d "%OUT_DIR%" -sourcepath "%SRC_DIR%" "%SRC_DIR%"\com\bioterra\game\*.java "%SRC_DIR%"\com\bioterra\game\screen\*.java

if %ERRORLEVEL% neq 0 (
    echo Compilation failed!
    exit /b 1
)

echo Build successful!
