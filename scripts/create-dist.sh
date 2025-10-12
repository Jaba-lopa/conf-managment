#!/bin/bash
set -e

#Функция ожидания Enter перед завершением
pause_if_interactive() {
    if [ -t 0 ]; then
        echo ""
        read -p "Нажмите Enter для выхода..."
    fi
}

version="1.0.0"
jarName="Emulator.jar"

while [[ $# -gt 0 ]]; do
    case "$1" in
        --version)
            version="$2"
            shift 2
            ;;
        *)
            echo "Неизвестный аргумент: $1"
            pause_if_interactive
            exit 1
            ;;
    esac
done

# Настройки
appName="emulator"
projectRoot="$(cd "$(dirname "$0")/.." && pwd)"
distDir="$projectRoot/dist/${appName}-v${version}"
jarFile="$projectRoot/out/${jarName}"
jreDir="$projectRoot/jre"

zipFile="$projectRoot/dist/${appName}-v${version}.zip"
tarFile="$projectRoot/dist/${appName}-v${version}.tar.gz"

RED="\033[0;31m"
NC="\033[0m"

if [ ! -f "$jarFile" ]; then
    echo -e "${RED}Не найден jar-файл: $jarFile${NC}"
    pause_if_interactive
    exit 1
fi

if [ ! -d "$jreDir" ]; then
    echo -e "${RED}Не найден JRE: $jreDir${NC}"
    pause_if_interactive
    exit 1
fi

# Подготовка директории
rm -rf "$distDir"
mkdir -p "$distDir"

cp "$jarFile" "$distDir/$jarName"
cp -r "$jreDir" "$distDir/jre"

# Launcher.sh
cat > "$distDir/launcher.sh" << EOF
#!/bin/bash

DIR="\$(dirname "\$0")"
"\$DIR/jre/bin/java" -jar "\$DIR/$jarName" "\$@"

if [ \$? -ne 0 ]; then
    read -p "Нажмите Enter для выхода..."
    exit 1
fi
EOF
chmod +x "$distDir/launcher.sh"

# Launcher.bat
cat > "$distDir/launcher.bat" << EOF
@echo off
chcp 65001 >nul
setlocal

rem Запуск через встроенный JRE
"%~dp0jre\bin\java.exe" -jar "%~dp0$jarName" %*

if errorlevel 1 (
    pause
    exit /b 1
)
EOF

echo -e "Дистрибутив собран: $distDir"

# Копирование папки test/
cp -r "$projectRoot/src/resources/test/" "$distDir"
echo -e "Директория test/ перенесена в дистрибутив"

# Копирование папки e2e-test/
mkdir -p "$distDir/e2e-tests/"
mkdir -p "$distDir/e2e-tests/out/"
cp "$projectRoot/e2e-tests/out/ShellSystemTester.jar" "$distDir/e2e-tests/out/ShellSystemTester.jar"

cat > "$distDir/e2e-tests/e2e-tests.run.sh" << 'EOF'
#!/bin/bash

projectDir="../"

"$projectDir/jre/bin/java" -jar "$projectDir/e2e-tests/out/ShellSystemTester.jar" \
    "$projectDir\\jre\\" \
    "$projectDir\\Emulator.jar" \
    "--vfs=resources\\complex.zip" \
    "--script=resources\\startup.sh"

if [ $? -ne 0 ]; then
    read -p "Нажмите Enter для выхода..."
    exit 1
fi

read -p "Нажмите Enter для выхода..."
EOF
chmod +x "$distDir/e2e-tests/e2e-tests.run.sh"

cp -r "$projectRoot/e2e-tests/resources/" "$distDir/e2e-tests/"

echo -e "Директория e2e-tests/ перенесена в дистрибутив"

# Архивация
rm -f "$zipFile" "$tarFile"

if command -v zip &> /dev/null; then
    (cd "$projectRoot/dist" && zip -r "$(basename "$zipFile")" "$(basename "$distDir")" >/dev/null)
    echo -e "ZIP архив создан: $zipFile"

elif command -v powershell &> /dev/null || command -v powershell.exe &> /dev/null || command -v pwsh &> /dev/null; then
    if command -v pwsh &> /dev/null; then
        PS_CMD="pwsh"
    elif command -v powershell &> /dev/null; then
        PS_CMD="powershell"
    else
        PS_CMD="powershell.exe"
    fi

    if command -v cygpath &> /dev/null; then
        winDistDir=$(cygpath -w "$distDir")
        winZipFile=$(cygpath -w "$zipFile")
    else
        winDistDir="$distDir"
        winZipFile="$zipFile"
    fi

    "$PS_CMD" -NoLogo -NoProfile -Command "Compress-Archive -Force -Path '$winDistDir/*' -DestinationPath '$winZipFile'"
    echo -e "ZIP архив создан (через PowerShell): $zipFile"

else
    echo -e "${RED}Нет zip-утилиты и PowerShell. ZIP не создан.${NC}"
fi

if command -v tar &> /dev/null; then
    tar -czf "$tarFile" -C "$projectRoot/dist" "$(basename "$distDir")"
    echo -e "TAR.GZ архив создан: $tarFile"
fi

# Завершение
pause_if_interactive