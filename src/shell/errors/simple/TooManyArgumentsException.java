package shell.errors.simple;

import shell.errors.SimpleCommandException;

public class TooManyArgumentsException extends SimpleCommandException {

    public TooManyArgumentsException(String command, String message) {
        super(command,
                message.equals("")
                ? "too many arguments"
                : message);
    }
};
