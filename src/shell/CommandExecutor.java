package shell;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import shell.commands.*;

public class CommandExecutor {

    private static final Map<String, Command> commands = new HashMap<>();
    private static final Pattern ENV_VAR_PATTERN = Pattern.compile("\\$([A-Za-z_][A-Za-z0-9_]*)");

    // Добавление всех комманд
    static {
        commands.put("ls", new CommandLs());
        commands.put("cd", new CommandCd());
        commands.put("exit", new CommandExit());
    }

    public void execute(String command) {
        String[] parser = command.split("\\s+", 2);
        String comm = parser[0];

        String commArgsLine = parser.length > 1
                ? parseEnvVar(parser[1])
                : "";

        if (commArgsLine == null) {
            return;
        }

        String[] commArgs = commArgsLine.equals("")
                ? new String[0]
                : parseCommandArgs(commArgsLine);

        if (CommandExecutor.commands.containsKey(comm)) {
            CommandExecutor.commands.get(comm).execute(commArgs);

        } else {
            System.out.println("Неизвестная команда " + comm);
        }
    }

    public static String parseEnvVar(String line) {
        if (line == null) {
            return null;
        }

        Matcher matcher = ENV_VAR_PATTERN.matcher(line);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String varValue = System.getenv(matcher.group(1));

            if (varValue == null) {
                System.err.println("Неизвестная переменная окружения " + matcher.group(0));
                return null;
            }

            matcher.appendReplacement(result, Matcher.quoteReplacement(varValue));
        }

        matcher.appendTail(result);
        return result.toString();
    }

    public static String[] parseCommandArgs(String line) {
        List<String> args = new ArrayList<>();
        StringBuilder currentArg = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (ch == '"') {

                inQuotes = !inQuotes;

            } else if (ch == ' ' && !inQuotes) {

                if (currentArg.length() > 0) {
                    args.add(currentArg.toString());
                    currentArg.setLength(0);
                }

            } else {
                currentArg.append(ch);
            }
        }

        if (currentArg.length() > 0) {
            args.add(currentArg.toString());
        }

        return args.toArray(new String[0]);
    }
};
