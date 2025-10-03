package shell.commands;

import shell.Config;
import shell.VirtualFileSystem;
import shell.errors.*;

public class CommandCd extends Command {

    private final Config config;

    public CommandCd(Config config) {
        this.config = config;
    }

    @Override
    public boolean execute(String[] args)
            throws NotLoadedVFS, TooManyArgumentsException, NotADirectoryException, NoSuchDirectoryException {

        VirtualFileSystem vfs = config.getVfs();

        if (vfs == null) {
            throw new NotLoadedVFS("cd");
        }

        if (args.length > 1) {
            throw new TooManyArgumentsException("cd");
        }

        String targetPath = args.length == 0 ? "/" : args[0];

        try {
            vfs.changeCurrentPath(targetPath);
            return true;

        } catch (NotADirectoryException e) {
            throw new NotADirectoryException("cd");

        } catch (NoSuchDirectoryException e) {
            throw new NoSuchDirectoryException("cd");
        }

    }
};
