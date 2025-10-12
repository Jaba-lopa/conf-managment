package shell.errors.simple;

import shell.errors.SimpleCommandException;

public class NotLoadedVFS extends SimpleCommandException {

    public NotLoadedVFS(String command, String message) {
        super(command,
                message.equals("")
                ? "not loaded VFS"
                : message);
    }
};
