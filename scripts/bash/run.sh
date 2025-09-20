#!/bin/bash

projectDir="$(dirname "$0")/../../"
outDir="$projectDir/out"
jarDir="$outDir/Emulator.jar"

if ! command -v java &> /dev/null; then
    echo "Не найден java"
    exit 1
fi

if [ ! -d "$outDir/classes" ]; then
    echo "Не найдена директория out/classes"
    exit 1
fi

clear

java -Dfile.encoding=UTF-8 -jar "$jarDir" "$@"

if [ $? -ne 0 ]; then
    echo "Ошибка запуска $jarDir через java"
    read -p "Нажмите Enter для выхода..."
    exit 1
fi