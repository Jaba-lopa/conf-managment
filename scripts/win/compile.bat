@echo off
setlocal

set "projectDir=%~dp0..\..\"
set "outDir=%projectDir%out"
set "srcDir=%projectDir%src"

where javac >nul 2>&1
if %errorlevel% neq 0 (
    echo "Не найден javac"
    exit /b 1
)

@REM Очищение папки out/classes перед компиляцией
if exist "%outDir%\classes" (
    rmdir /s /q "%outDir%\classes"
)

mkdir "%outDir%\classes" 2>nul

javac -encoding UTF-8 -d "%outDir%\classes" "%srcDir%\shell\*.java" "%srcDir%\shell\commands\*.java" "%srcDir%\shell\errors\*.java" "%srcDir%\shell\fs\*.java" "%srcDir%\shell\errors\simple\*.java" "%srcDir%\shell\errors\detailed\*.java"

if %errorlevel% neq 0 (
    echo Ошибка компиляции
    exit /b 1
)

echo Успешная компиляция: out\classes