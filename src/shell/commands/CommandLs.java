package shell.commands;

import shell.Config;
import shell.errors.simple.InvalidOptionException;
import shell.errors.simple.NotLoadedVFS;
import shell.fs.VirtualFileSystem;

public class CommandLs extends Command {

    private Config config;

    public CommandLs(Config config) {
        this.config = config;
    }

    @Override
    public boolean execute(String[] args) throws NotLoadedVFS, InvalidOptionException {

        VirtualFileSystem vfs = config.getVfs();

        if (vfs == null) {
            throw new NotLoadedVFS("ls", "");
        }

        if (args.length != 0) {
            if (args[0].equals("-l")) {
                for (String element : vfs.listDirectoryLong(vfs.getCurrentPath())) {
                    System.out.println(element);
                }

            } else {
                throw new InvalidOptionException("ls", "invalid option: " + args[0]);
            }

        } else {
            for (String element : vfs.listDirectory(vfs.getCurrentPath())) {
                System.out.println(element);
            }
        }

        return true;
    }
};
