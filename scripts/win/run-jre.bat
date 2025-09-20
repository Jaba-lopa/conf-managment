@echo off
setlocal

set "projectDir=%~dp0..\..\"
set "jarDir=%projectDir%out\Emulator.jar"
set "jreDir=%projectDir%jre"

if not exist "%jreDir%" (
    echo Не найдена директория jre/
    exit /b 1
)

cls

"%jreDir%\bin\java.exe" -Dfile.encoding=UTF-8 -jar "%jarDir%" %*

if %errorlevel% neq 0 (
    echo Ошибка запуска %jarDir% через %jreDir%
    pause
    exit /b 1
)