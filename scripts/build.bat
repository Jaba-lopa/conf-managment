@echo off
chcp 65001 >nul

echo Компиляция...
call "%~dp0win\compile.bat"

echo.
echo Сборка jar файла...
call "%~dp0win\build-jar.bat"

echo.
echo Сборка jre...
call "%~dp0win\build-jre.bat"

echo.
echo Запуск out\Emulator.jar...
call "%~dp0win\run-jre.bat" %*