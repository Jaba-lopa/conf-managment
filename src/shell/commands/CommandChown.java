package shell.commands;

import shell.Config;
import shell.errors.detailed.NoSuchFileOrDirectoryException;
import shell.errors.simple.InvalidOptionException;
import shell.errors.simple.NotLoadedVFS;
import shell.fs.VirtualFileSystem;

public class CommandChown extends Command {

    private final Config config;

    public CommandChown(Config config) {
        this.config = config;
    }

    @Override
    public boolean execute(String[] args)
            throws NotLoadedVFS, InvalidOptionException,
            NoSuchFileOrDirectoryException {
        VirtualFileSystem vfs = config.getVfs();
        if (vfs == null) {
            throw new NotLoadedVFS("chown", "");
        }

        if (args.length < 2) {
            throw new InvalidOptionException("chown", "invalid option: more options were excepted");
        }

        try {
            for (int i = 1; i < args.length; i++) {
                vfs.changeOwnerByPath(args[0], args[i]);
            }
            return true;

        } catch (NoSuchFileOrDirectoryException e) {
            throw new NoSuchFileOrDirectoryException("chown", "", e.getDetail());
        }
    }
};
