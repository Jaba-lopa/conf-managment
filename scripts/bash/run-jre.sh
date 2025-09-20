#!/bin/bash

projectDir="$(dirname "$0")/../../"
jarDir="$projectDir/out/Emulator.jar"
jreDir="$projectDir/jre"

if [ ! -d "$jreDir" ]; then
    echo "Не найдена директория jre/"
    exit 1
fi

clear

"$jreDir/bin/java" -Dfile.encoding=UTF-8 -jar "$jarDir" "$@"

if [ $? -ne 0 ]; then
    echo "Ошибка запуска $jarDir через $jreDir"
    read -p "Нажмите Enter для выхода..."
    exit 1
fi