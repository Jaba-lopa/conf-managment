package shell.commands;

import shell.Config;
import shell.VirtualFileSystem;
import shell.errors.NotLoadedVFS;

public class CommandLs extends Command {

    private Config config;

    public CommandLs(Config config) {
        this.config = config;
    }

    @Override
    public boolean execute(String[] args) throws NotLoadedVFS {

        VirtualFileSystem vfs = config.getVfs();

        if (vfs == null) {
            throw new NotLoadedVFS("ls");
        }

        for (String element : vfs.listDirectory(vfs.getCurrentPath())) {
            System.out.println(element);
        }

        return true;
    }
};
