#!/bin/bash

projectDir="$(dirname "$0")/../../"
jarDir="$projectDir/out/Emulator.jar"
jreDir="$projectDir/jre"

if ! command -v jlink &> /dev/null; then
    echo "Не найден jlink"
    exit 1
fi

if [ ! -f "$jarDir" ]; then
    echo "Не найден jar файл"
    exit 1
fi

if [ ! -d "$jreDir" ]; then
    jlinkModules=$(jdeps --print-module-deps "$jarDir" 2>&1)

    if [ $? -ne 0 ]; then
        echo "Ошибка при анализе зависимостей: $jlinkModules"
        exit 1
    fi

    if [ -z "$jlinkModules" ]; then
        jlinkModules="java.base"
    fi

    jlink \
        --module-path "$JAVA_HOME/jmods" \
        --add-modules "$jlinkModules" \
        --output "$jreDir" \
        --strip-debug \
        --no-header-files \
        --no-man-pages

    echo "Директория jre собрана: jre/"
else
    echo "Директория jre уже собрана: jre/"
fi