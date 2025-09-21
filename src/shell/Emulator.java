package shell;

public class Emulator {

    public static void main(String[] args) {
        Config config = Config.fromArgs(args);

        Shell shell = new Shell(config);

        if (config.getScriptPath() != null && !config.getScriptPath().toString().isEmpty()) {
            shell.runStartupScript();
        }

        shell.runInteractive();
    }
};
