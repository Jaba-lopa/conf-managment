package shell.commands;

import java.util.Arrays;

public class CommandCd extends Command {

    @Override
    public boolean execute(String[] args) {
        System.out.println("cd, " + Arrays.toString(args));
        return true;
    }
};
