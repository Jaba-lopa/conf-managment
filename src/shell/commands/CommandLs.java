package shell.commands;

import java.util.Arrays;

public class CommandLs extends Command {

    @Override
    public boolean execute(String[] args) {
        System.out.println("ls, " + Arrays.toString(args));
        return true;
    }
};
