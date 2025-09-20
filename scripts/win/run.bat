@echo off
setlocal

set "projectDir=%~dp0..\..\"
set "outDir=%projectDir%out"
set "jarDir=%outDir%\Emulator.jar"

where java >nul 2>&1
if %errorlevel% neq 0 (
    echo Не найден java
    exit /b 1
)

if not exist "%outDir%\classes" (
    echo Не найдена директория out\classes
    exit /b 1
)

cls

java -Dfile.encoding=UTF-8 -jar "%jarDir%" %*

if %errorlevel% neq 0 (
    echo Ошибка запуска %jarDir% через java
    pause
    exit /b 1
)