# Стартовый скрипт не найден
# VFS не передан

distRoot="$(cd "$(dirname "$0")/../../" && pwd)"

"$distRoot/jre/bin/java" -Dfile.encoding=UTF-8 -jar "$distRoot/Emulator.jar" \
    "--script=$distRoot/test/startup/some-startup.sh"