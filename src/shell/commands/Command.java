package shell.commands;

import shell.errors.detailed.*;
import shell.errors.simple.*;

public abstract class Command {

    public abstract boolean execute(String[] args)
            throws NotLoadedVFS, TooManyArgumentsException, NotADirectoryException,
            NoSuchDirectoryException, NotAFileException,
            NoSuchFileOrDirectoryException, InvalidOptionException, AlreadyExistException;
};
