package shell;

import java.util.Scanner;

public class Shell {

    private CommandExecutor commandExecutor;

    public Shell() {
        this.commandExecutor = new CommandExecutor();
    }

    public void run() {
        String user_login = System.getenv("USERNAME");
        String user_platform = System.getenv("COMPUTERNAME");

        String command_prompt = user_login + "@" + user_platform + ":~$ ";

        // Чтение команд с консоли
        Scanner scanner = new Scanner(System.in, "UTF-8");

        while (true) {
            System.out.print(command_prompt);

            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }

            commandExecutor.execute(line);
        }
    }
};
