# Запускает через готовый jre тест
jreDir="..\jre"
jarPath="out\ShellSystemTester.jar"

"$jreDir/bin/java" -Dfile.encoding=UTF-8 -jar "$jarPath" \
    "$jreDir\\" \
    "..\out\Emulator.jar" \
    "--vfs=resources\complex.zip" \
    "--script=resources\startup.sh"

if [ $? -ne 0 ]; then
    echo "Ошибка запуска $jarPath через $jreDir"
    read -p "Нажмите Enter для выхода..."
    exit 1
fi

read -p "Нажмите Enter для выхода..."