#!/bin/bash

projectDir="$(dirname "$0")/../../"
outDir="$projectDir/out"
srcDir="$projectDir/src"

if ! command -v jar &> /dev/null; then
    echo "Не найден jar"
    exit 1
fi

if [ ! -d "$outDir/classes" ]; then
    echo "Не найдена директория out/classes"
    exit 1
fi

jar cfm "$outDir/Emulator.jar" "$srcDir/META-INF/manifest.mf" -C "$outDir/classes" .

if [ $? -ne 0 ]; then
    echo "Ошибка сборки jar файла"
    exit 1
fi

echo "jar файл собран: out/Emulator.jar"