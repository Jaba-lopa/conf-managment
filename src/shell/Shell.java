package shell;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Shell {

    private final CommandExecutor commandExecutor;
    private final Config config;

    private final String commandPromt = generatePromt();

    public Shell(Config config) {
        this.config = config;
        this.commandExecutor = new CommandExecutor(config);
    }

    private String generatePromt() {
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

    public void runInteractive() {
        // Чтение команд с консоли
        Scanner scanner = new Scanner(System.in, "UTF-8");

        while (true) {
            System.out.print(commandPromt);
            System.out.flush();

            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }

            try {
                commandExecutor.execute(line);

            } catch (Exception e) {
                System.err.println(e);
            }
        }
    }

    public void runStartupScript() {
        List<String> scriptLines = readScriptLines();

        // Произошла какая-то ошибка при попытке чтения файла
        if (scriptLines == null) {
            return;
        }

        executeScriptLines(scriptLines);
    }

    private List<String> readScriptLines() {
        Path path = config.getScriptPath();

        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);

        } catch (NoSuchFileException noSuchFule) {
            System.err.println("Startup script not found: " + noSuchFule.getMessage());
            return null;

        } catch (InvalidPathException invalidPath) {
            System.err.println("Invalid path: " + invalidPath.getMessage());
            return null;

        } catch (IOException e) {
            System.err.println("File I/O error: " + e.getMessage());
            return null;
        }
    }

    private void executeScriptLines(List<String> scriptLines) {
        for (String scriptLine : scriptLines) {
            scriptLine = scriptLine.trim();

            if (scriptLine.isEmpty()) {
                continue;
            }

            try {
                System.out.println(commandPromt + scriptLine);
                commandExecutor.execute(scriptLine);

            } catch (Exception e) {
                // Эмулятор не должен отображать ошибочные строки скрипта запуска на экране
            }
        }
    }
};
