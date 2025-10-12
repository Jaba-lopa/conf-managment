package shell.commands;

import shell.Config;
import shell.errors.detailed.NoSuchDirectoryException;
import shell.errors.detailed.NotADirectoryException;
import shell.errors.simple.NotLoadedVFS;
import shell.errors.simple.TooManyArgumentsException;
import shell.fs.VirtualFileSystem;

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
            throw new NotLoadedVFS("cd", "");
        }

        if (args.length > 1) {
            throw new TooManyArgumentsException("cd", "");
        }

        String targetPath = args.length == 0 ? "/" : args[0];

        try {
            vfs.changeCurrentPath(targetPath);
            return true;

        } catch (NotADirectoryException e) {
            throw new NotADirectoryException("cd", "", e.getDetail());

        } catch (NoSuchDirectoryException e) {
            throw new NoSuchDirectoryException("cd", "", e.getDetail());
        }

    }
};
