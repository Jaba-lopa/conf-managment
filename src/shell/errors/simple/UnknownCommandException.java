package shell.errors.simple;

import shell.errors.SimpleCommandException;

public class UnknownCommandException extends SimpleCommandException {

    public UnknownCommandException(String command, String message) {
        super(command,
                message.equals("")
                ? "unknown command"
                : message);
    }
};
