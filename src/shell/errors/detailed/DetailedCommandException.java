package shell.errors.detailed;

import shell.errors.SimpleCommandException;

public class DetailedCommandException extends SimpleCommandException {

    private final String detail;

    public DetailedCommandException(String command, String message, String argument) {
        super(command, message + ": " + argument);
        this.detail = argument;
    }

    public String getDetail() {
        return detail;
    }

};
