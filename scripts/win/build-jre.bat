@echo off
setlocal enabledelayedexpansion

set "projectDir=%~dp0..\..\"
set "jarDir=%projectDir%out\Emulator.jar"
set "jreDir=%projectDir%jre"

rem Проверка jlink
where jlink >nul 2>&1
if %errorlevel% neq 0 (
    echo Не найден jlink
    pause
    exit /b 1
)

rem Проверка jar
if not exist "%jarDir%" (
    echo Не найден jar файл: %jarDir%
    pause
    exit /b 1
)

rem Проверка JAVA_HOME
if not defined JAVA_HOME (
    echo Переменная JAVA_HOME не установлена
    pause
    exit /b 1
)

if not exist "%JAVA_HOME%\jmods" (
    echo Не найдена директория %JAVA_HOME%\jmods
    pause
    exit /b 1
)

rem Сборка JRE
if not exist "%jreDir%" (
    echo Анализ зависимостей через jdeps...

    rem Запускаем jdeps и сохраняем вывод
    set "jdepsOutput="
    for /f "delims=" %%m in ('jdeps --print-module-deps "%jarDir%" 2^>^&1') do set "jdepsOutput=%%m"

    rem Проверяем, была ли ошибка при выполнении jdeps
    if errorlevel 1 (
        echo Ошибка jdeps: !jdepsOutput!
        pause
        exit /b 1
    )

    rem Если вывод пустой — используем java.base
    if "!jdepsOutput!"=="" (
        set "jlinkModules=java.base"
    ) else (
        set "jlinkModules=!jdepsOutput!"
        set "jlinkModules=!jlinkModules: =,!"
    )

    echo Создание JRE с модулями: !jlinkModules!

    jlink --module-path "%JAVA_HOME%\jmods" --add-modules "!jlinkModules!" --output "%jreDir%" --strip-debug --no-header-files --no-man-pages

    if !errorlevel! neq 0 (
        echo Ошибка сборки JRE
        pause
        exit /b 1
    )

    echo Директория jre собрана: jre/
) else (
    echo Директория jre уже собрана: jre/
)