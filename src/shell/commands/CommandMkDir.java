package shell.commands;

import shell.Config;
import shell.errors.detailed.AlreadyExistException;
import shell.errors.detailed.NoSuchDirectoryException;
import shell.errors.simple.InvalidOptionException;
import shell.errors.simple.NotLoadedVFS;
import shell.fs.VirtualFileSystem;

public class CommandMkDir extends Command {

    private final Config config;

    public CommandMkDir(Config config) {
        this.config = config;
    }

    @Override
    public boolean execute(String[] args)
            throws NotLoadedVFS, InvalidOptionException, AlreadyExistException,
            NoSuchDirectoryException {
        VirtualFileSystem vfs = config.getVfs();
        if (vfs == null) {
            throw new NotLoadedVFS("mkdir", "");
        }

        if (args.length == 0) {
            throw new InvalidOptionException("mkdir", "invalid option: paths were excepted");
        }

        try {
            for (String arg : args) {
                vfs.createDirectory(arg);
            }

        } catch (AlreadyExistException e) {
            throw new AlreadyExistException("mkdir", "", e.getDetail());

        } catch (NoSuchDirectoryException e) {
            throw new NoSuchDirectoryException("mkdir", "", e.getDetail());
        }

        return true;
    }
};
