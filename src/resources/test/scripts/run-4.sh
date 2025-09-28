# Стартовый скрипт передан корректно
# VFS не найден

distRoot="$(cd "$(dirname "$0")/../../" && pwd)"

"$distRoot/jre/bin/java" -Dfile.encoding=UTF-8 -jar "$distRoot/Emulator.jar" \
    "--script=$distRoot/test/startup/startup.sh" \
    "--vfs=$distRoot/test/vfs/ultra.zip"