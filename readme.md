# Эмулятор языка оболочки ОС

## Общее описание

Минимальный прототип эмулятора для языка оболочки UNIX-подобной ОС, написанный на Java. Поддерживается ввод параметров запуска приложения. Подключена виртуальная файловая система. Поддержаны команды, имитирующие работу в UNIX-подобной командной строке.

## Описание всех функций и настроек

Запуск программы происходит через класс Emulator или через Emulator.jar.

### Параметры запуска

- `--vfs=ПУТЬ` Путь к ZIP-архиву виртуальной файловой системы;
- `--script=ПУТЬ` Путь к стартовому скрипту команд эмулятора.

### Реализованные команды:

- `exit` - завершает работу программы
- `ls [ОПЦИЯ]` - выводит на экран список файлов и папок внутри текущей директории, поддерживает опцию -l для вывода полной информации
- `cd [ПУТЬ]` - изменяет текущую рабочую директорию
- `head [ПУТЬ]` - выводит на экран первые 10 строк файла
- `cal` - выводит на экран календарь на текущий месяц
- `chown [ВЛАДЕЛЕЦ] [ПУТИ]` - изменяет владельца файла/директории
- `mkdir [ПУТИ]` - создаёт новую директорию

## Описание команд для сборки проекта

В папке scripts/ содержатся скрипты для запуска приложения: **scripts/win/** для windows, **scripts/bash/** для linux|macOS.

Скрипт **build** внутри scripts/ поочерёдно вызывает скрипты из scripts/win/ или scripts/bash/.

### Назначение скриптовых файлов .bat и .sh:

- compile для компиляции файлов приложения;
- build-jar для сборки .jar файла;
- build-jre для сборки jre;
- run-jre для запуска приложения через jre/ внутри проекта;
- run для запуска приложения через команду java.

## Дистрибутив

Название дистрибутива содержит имя и версию проекта. Запуск происходит через Emulator.jar при помощи скриптов **launcher.sh** и **launcher.bat**.

Папка test/ содержит:

- тестовые скрипты реальной ОС, в которой запускается приложение с разными настройками параметров запуска;
- тестовые стартовые скрипты внутри папки **startup/**;
- тестовые .zip архивы VFS.

Папка e2e-tests/ содержит:

- .jar файл программы-тестера;
- vfs и стартовый скрипт внутри resources/;
- скрипт запуска e2e-тестирования.

### Генерация дистрибутива

Для создания дистрибутива необходимо запустить скрипт **create-dist.sh**. Есть возможность указать конкретную версию дистрибутива при помощи флага **--version**.

### Примеры запуска

jre/bin/java -jar Emulator.jar

jre/bin/java -jar Emulator.jar --script=./script/run-1.sh

jre/bin/java -jar Emulator.jar --vfs=./vfs/medium.zip

jre/bin/java -jar Emulator.jar --vfs=./vfs/complex.zip --script=./script/run-2.sh

## Системное / E2E тестирование

Добавлены 3 сценария тестирования работы **всей программы**:

- --vfs=e2e-tests/resources/complex.zip
- --vfs=e2e-tests/resources/complex.zip --script=e2e-tests/resources/startup.sh
- --script=e2e-tests/resources/startup.sh

## Примеры использования

Запуск программы `./launcher.sh --vfs=test/vfs/complex.zip`

Структура **complex.zip**:

- docs/
  - api/...
  - guides/...
- scripts/
  - bash/...
  - win/...
  - build.bat
  - build.sh
- src/
  - main/
    - java/...
    - resources/...
  - test/
    - java/...
- encryptedBase64.b64
- readme.md

### Ввод

```console
ls
cd fakePath/
cd ././/src/./main///java
cal
cd
mkdir test1
chown admin src docs test2 readme.md
ls -l
head readme
head encryptedBase64.b64
exit
```

### Вывод

```console
docs/
encryptedBase64.b64
readme.md
scripts/
src/
cd: no such directory: /fakePath
    OCTOBER 2025
Mo Tu We Th Fr Sa Su
       1  2  3  4  5
 6  7  8  9 10 11 12
13 14 15 16 17 18 19
20 21 22 23 24 25 26
27 28 29 30 31

chown: no such file or directory: /test2
       admin  Directory  docs/
        root  File       encryptedBase64.b64
        root  File       readme.md
        root  Directory  scripts/
       admin  Directory  src/
        root  Directory  test1/
head: no such file or directory: /readme
Some text in Base64 format
1 2 3 4 5 6
3)
4)
5)


Test text
```
