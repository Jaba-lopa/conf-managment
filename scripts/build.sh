#!/bin/bash

echo "⚙️ Компиляция..."
./bash/compile.sh

echo ""
echo "📦 Сборка jar файла..."
./bash/build-jar.sh

echo ""
echo "🧩 Сборка jre..."
./bash/build-jre.sh

echo ""
echo "🚀 Запуск out/Emulator.jar..."
./bash/run-jre.sh "$@"