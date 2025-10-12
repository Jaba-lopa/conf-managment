# Стартовый скрипт 5 этапа передан корректно
# VFS complex.zip передан корректно

distRoot="$(cd "$(dirname "$0")/../../" && pwd)"

"$distRoot/jre/bin/java" -Dfile.encoding=UTF-8 -jar "$distRoot/Emulator.jar" \
    "--script=$distRoot/test/startup/startup-3.sh" \
    "--vfs=$distRoot/test/vfs/complex.zip"