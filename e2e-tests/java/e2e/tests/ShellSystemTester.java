package e2e.tests;

import e2e.fakes.FakeCal;
import java.util.ArrayList;
import java.util.List;

// Для тестирования VFS используется complex.zip
// Для тестирования Стартового скрипта используется startup.sh
public class ShellSystemTester {

    private static final String commandPrompt = generatePrompt();
    private static final List<ShellTestCase> testCases = new ArrayList<>();

    private static final String BLUE = "\u001B[36;1m";
    private static final String RESET = "\u001B[0m";

    public static void main(String[] args) throws Exception {
        validArguments(args);

        String jrePath = args[0].endsWith("\\") ? args[0] : args[0] + "\\";
        String appJarPath = args[1];
        String vfsPath = args.length >= 3 ? args[2].replace("--vfs=", "") : null;
        String startupScriptPath = args.length >= 4 ? args[3].replace("--script=", "") : null;

        printLaunchParam(jrePath, appJarPath, vfsPath, startupScriptPath);

        // СЦЕНАРИЙ: Запуск с VFS complex.zip без стартового скрипта
        List<ShellTestCase> vfsTestCases1 = buildVfsTestCases(vfsPath);
        ShellTestScene sceneWithVfs = new ShellTestScene(
                "Only VFS complex.zip",
                generateCommandToPB(jrePath, appJarPath, vfsPath, null),
                vfsTestCases1);
        sceneWithVfs.run();

        // СЦЕНАРИЙ: Запуск со стартовым скриптом startup.sh и VFS complex.zip
        List<ShellTestCase> vfsTestCases2 = buildScriptVfsTestCases(vfsPath);
        ShellTestScene sceneWithVfsAndScript = new ShellTestScene(
                "VFS complex.zip and SCRIPT startup.sh",
                generateCommandToPB(jrePath, appJarPath, vfsPath, startupScriptPath),
                vfsTestCases2);
        sceneWithVfsAndScript.run();

        // СЦЕНАРИЙ: Запуск со стартовым скриптом startup.sh без VFS
        List<ShellTestCase> vfsTestCases3 = buildScriptTestCases();
        ShellTestScene sceneWithScript = new ShellTestScene(
                "Only SCRIPT startup.sh",
                generateCommandToPB(jrePath, appJarPath, null, startupScriptPath),
                vfsTestCases3);
        sceneWithScript.run();
    }

    private static void validArguments(String[] args) {
        if (args.length < 2) {
            System.err.println("More arguments (>= 2) were excepted");
            System.err.println("Structure: [JRE PATH] [JAR PATH] [VFS] [SCRIPT]");
            System.exit(1);
        }
    }

    private static void printLaunchParam(String jrePath, String appJarPath, String vfsPath, String startupScriptPath) {
        System.out.println("LAUNCH PARAMETERS");
        System.out.println(BLUE + "JRE:" + RESET + " " + jrePath);
        System.out.println(BLUE + "JAR:" + RESET + " " + appJarPath);
        System.out.println(BLUE + "VFS:" + RESET + " " + vfsPath);
        System.out.println(BLUE + "SCRIPT:" + RESET + " " + startupScriptPath);
        System.out.println();
    }

    private static String generatePrompt() {
        String username;
        String hostname;

        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            username = System.getenv("USERNAME");
            hostname = System.getenv("COMPUTERNAME");

        } else {
            username = System.getenv("USER");
            hostname = System.getenv("HOSTNAME");
        }

        if (username == null || username.trim().isEmpty()) {
            username = "admin";
        }
        if (hostname == null || hostname.trim().isEmpty()) {
            hostname = "localhost";
        }

        return username + "@" + hostname + ":~$ ";
    }

    private static List<String> generateCommandToPB(String jrePath, String appJarPath, String vfsPath, String startupScriptPath) {
        List<String> commandToProcessBuilder = new ArrayList<>();
        commandToProcessBuilder.add(jrePath + "bin\\java");
        commandToProcessBuilder.add("-jar");
        commandToProcessBuilder.add(appJarPath);
        if (vfsPath != null) {
            commandToProcessBuilder.add("--vfs=" + vfsPath);
        }
        if (startupScriptPath != null) {
            commandToProcessBuilder.add("--script=" + startupScriptPath);
        }
        return commandToProcessBuilder;
    }

    //! Тест-кейсы для разных сценариев
    // СЦЕНАРИЙ: Запуск с VFS complex.zip без стартового скрипта
    private static List<ShellTestCase> buildVfsTestCases(String vfsPath) {
        List<ShellTestCase> testCases = new ArrayList<>();

        testCases.add(new ShellTestCase("Loading VFS complex.zip", "", "VFS is loaded " + vfsPath));
        testCases.add(new ShellTestCase("cd without arguments", "cd", null));
        testCases.add(new ShellTestCase("cal in october, 2025", "cal", new FakeCal().execute()));
        testCases.add(new ShellTestCase("ls in root", "ls -l",
                "        root  Directory  docs/\n"
                + "        root  File       encryptedBase64.b64\n"
                + "        root  File       readme.md\n"
                + "        root  Directory  scripts/\n"
                + "        root  Directory  src/"
        ));
        testCases.add(new ShellTestCase(
                "cd no normalize path",
                "cd ././//./../..///./docs/././api/", null));
        testCases.add(new ShellTestCase(
                "chown to admin",
                "chown admin index.html index2.html",
                "chown: no such file or directory: /docs/api/index2.html"));
        testCases.add(new ShellTestCase("ls after chown", "ls -l",
                "       admin  File       index.html\n"
                + "        root  File       style.css"
        ));
        testCases.add(new ShellTestCase("exit", "exit", null));

        return testCases;
    }

    // СЦЕНАРИЙ: Запуск со стартовым скриптом startup.sh и VFS complex.zip
    private static List<ShellTestCase> buildScriptVfsTestCases(String vfsPath) {
        List<ShellTestCase> testCases = new ArrayList<>();

        testCases.add(new ShellTestCase("Loading VFS complex.zip", "", "VFS is loaded " + vfsPath));
        testCases.add(new ShellTestCase("SCRIPT: cd wrong path", "", "cd test/"));
        testCases.add(new ShellTestCase("SCRIPT: ls -l in root", "",
                "ls -l\n"
                + "        root  Directory  docs/\n"
                + "        root  File       encryptedBase64.b64\n"
                + "        root  File       readme.md\n"
                + "        root  Directory  scripts/\n"
                + "        root  Directory  src/"
        ));
        testCases.add(new ShellTestCase("SCRIPT: chown wrong path", "", "chown admin src docs test readme.md"));
        testCases.add(new ShellTestCase("SCRIPT: ls -l in root", "",
                "ls -l\n"
                + "       admin  Directory  docs/\n"
                + "        root  File       encryptedBase64.b64\n"
                + "        root  File       readme.md\n"
                + "        root  Directory  scripts/\n"
                + "       admin  Directory  src/"
        ));
        testCases.add(new ShellTestCase("SCRIPT: cd no normalized path ././/.///./././src/./././", "", "cd ././/.///./././src/./././"));
        testCases.add(new ShellTestCase("SCRIPT: mkdir no such directory", "", "mkdir test2/test3"));
        testCases.add(new ShellTestCase("SCRIPT: mkdir test2", "", "mkdir test2"));
        testCases.add(new ShellTestCase("SCRIPT: cal current month", "", "cal\n" + new FakeCal().execute()));
        testCases.add(new ShellTestCase("SCRIPT: mkdir test2/test3 test4", "", "mkdir test2/test3 test4"));
        testCases.add(new ShellTestCase("SCRIPT: chown no args", "", "chown"));
        testCases.add(new ShellTestCase("SCRIPT: chown no paths", "", "chown admin"));
        testCases.add(new ShellTestCase("SCRIPT: ls -l in /src", "",
                "ls -l\n"
                + "        root  Directory  main/\n"
                + "        root  Directory  test/\n"
                + "        root  Directory  test2/\n"
                + "        root  Directory  test4/"
        ));
        testCases.add(new ShellTestCase("SCRIPT: cd .././././", "", "cd .././././"));
        testCases.add(new ShellTestCase("SCRIPT: head wrong /readme", "", "head readme"));
        testCases.add(new ShellTestCase("SCRIPT: head /readme.md", "",
                "head readme.md\n"
                + "# It's simple readme.md file\n"
                + "\n"
                + "## Head 1\n"
                + "\n"
                + "## Head 2\n"
                + "\n"
                + "- some\n"
                + "- some\n"
                + "- some\n"
        ));
        testCases.add(new ShellTestCase("exit", "exit", null));
        return testCases;
    }

    // СЦЕНАРИЙ: Запуск со стартовым скриптом startup.sh без VFS
    private static List<ShellTestCase> buildScriptTestCases() {
        List<ShellTestCase> testCases = new ArrayList<>();

        testCases.add(new ShellTestCase("SCRIPT: cd wrong path", "", "cd test/"));
        testCases.add(new ShellTestCase("SCRIPT: ls -l in root", "", "ls -l"));
        testCases.add(new ShellTestCase("SCRIPT: chown wrong path", "", "chown admin src docs test readme.md"));
        testCases.add(new ShellTestCase("SCRIPT: ls -l in root", "", "ls -l"));
        testCases.add(new ShellTestCase("SCRIPT: cd no normalized path ././/.///./././src/./././", "", "cd ././/.///./././src/./././"));
        testCases.add(new ShellTestCase("SCRIPT: mkdir no such directory", "", "mkdir test2/test3"));
        testCases.add(new ShellTestCase("SCRIPT: mkdir test2", "", "mkdir test2"));
        testCases.add(new ShellTestCase("SCRIPT: cal current month", "", "cal\n" + new FakeCal().execute()));
        testCases.add(new ShellTestCase("SCRIPT: mkdir test2/test3 test4", "", "mkdir test2/test3 test4"));
        testCases.add(new ShellTestCase("SCRIPT: chown no args", "", "chown"));
        testCases.add(new ShellTestCase("SCRIPT: chown no paths", "", "chown admin"));
        testCases.add(new ShellTestCase("SCRIPT: ls -l in /src", "", "ls -l"));
        testCases.add(new ShellTestCase("SCRIPT: cd .././././", "", "cd .././././"));
        testCases.add(new ShellTestCase("SCRIPT: head wrong /readme", "", "head readme"));
        testCases.add(new ShellTestCase("SCRIPT: head /readme.md", "", "head readme.md"));
        testCases.add(new ShellTestCase("exit", "exit", null));

        return testCases;
    }
};
