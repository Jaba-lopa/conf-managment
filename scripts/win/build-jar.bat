@echo off
setlocal

set "projectDir=%~dp0..\..\"
set "outDir=%projectDir%out"
set "srcDir=%projectDir%src"

where jar >nul 2>&1
if %errorlevel% neq 0 (
    echo Не найден jar
    exit /b 1
)

if not exist "%outDir%\classes" (
    echo Не найдена директория out\classes
    exit /b 1
)

jar cfm "%outDir%\Emulator.jar" "%srcDir%\META-INF\manifest.mf" -C "%outDir%\classes" .

if %errorlevel% neq 0 (
    echo Ошибка сборки jar файла
    exit /b 1
)

echo jar файл собран: out\Emulator.jar