package shell.commands;

import shell.Config;

public class CommandConfDump extends Command {

    private final Config config;

    public CommandConfDump(Config config) {
        this.config = config;
    }

    @Override
    public boolean execute(String[] args) {
        config.dump();
        return true;
    }
};
