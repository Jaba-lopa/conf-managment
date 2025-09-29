package shell.errors;

public class NotAFileException extends Exception {

    public NotAFileException() {
        super("Not a file");
    }

    public NotAFileException(String command) {
        super(command + ": not a file");
    }
};
