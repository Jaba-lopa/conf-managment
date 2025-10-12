package shell.errors.simple;

import shell.errors.SimpleCommandException;

public class InvalidOptionException extends SimpleCommandException {

    public InvalidOptionException(String command, String message) {
        super(command,
                message.equals("")
                ? "invalid option"
                : message);
    }
};
