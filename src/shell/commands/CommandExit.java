package shell.commands;

public class CommandExit extends Command {

    @Override
    public boolean execute(String[] args) {
        System.exit(0);
        return true;
    }
};
