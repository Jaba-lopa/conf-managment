package shell.commands;

import java.nio.file.NoSuchFileException;
import shell.errors.*;

public abstract class Command {

    public abstract boolean execute(String[] args)
            throws NotLoadedVFS, TooManyArgumentsException, NotADirectoryException,
            NoSuchDirectoryException, NoSuchFileException, NotAFileException,
            NoSuchFileOrDirectoryException;
};
