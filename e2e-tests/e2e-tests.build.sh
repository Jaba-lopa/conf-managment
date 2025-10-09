#!/bin/bash

# Компилирует класс системного теста
javac -encoding UTF-8 -d "out/classes/" \
    "java/e2e/tests/*.java" \
    "java/e2e/fakes/*.java"

# Формирует .jar файл системного теста
outDir="out/"

if ! command -v jar &> /dev/null; then
    echo "Не найден jar"
    exit 1
fi

if [ ! -d "$outDir" ]; then
    echo "Не найдена директория $outDir"
    exit 1
fi

jar cfm "$outDir/ShellSystemTester.jar" "./META-INF/manifest.mf" -C "$outDir/classes" .

if [ $? -ne 0 ]; then
    echo "Ошибка сборки jar файла"
    exit 1
fi

echo "jar файл собран: ShellSystemTester.jar"
read -p "Нажмите Enter для выхода..."