#!/bin/bash

projectDir="$(dirname "$0")/../../"
outDir="$projectDir/out"
srcDir="$projectDir/src"

if ! command -v javac &> /dev/null; then
    echo "Не найден javac"
    exit 1
fi

mkdir -p "$outDir/classes"

javac -encoding UTF-8 -d "$outDir/classes" \
    "$srcDir/shell/"*.java  \
    "$srcDir/shell/commands/"*.java \
    "$srcDir/shell/errors/"*.java \
    "$srcDir/shell/fs/"*.java \
    "$srcDir/shell/errors/simple/"*.java \
    "$srcDir/shell/errors/detailed/"*.java

if [ $? -ne 0 ]; then
    echo "Ошибка компиляции"
    exit 1
fi

echo "Успешная компиляция: out/classes"