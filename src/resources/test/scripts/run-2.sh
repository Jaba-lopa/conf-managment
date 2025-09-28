# Стартовый скрипт не передан
# VFS medium.zip передан корректно

distRoot="$(cd "$(dirname "$0")/../../" && pwd)"

"$distRoot/jre/bin/java" -Dfile.encoding=UTF-8 -jar "$distRoot/Emulator.jar" \
    "--vfs=$distRoot/test/vfs/medium.zip"