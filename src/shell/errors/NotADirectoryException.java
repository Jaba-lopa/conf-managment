package shell.errors;

public class NotADirectoryException extends Exception {

    public NotADirectoryException() {
        super("Not a directory");
    }

    public NotADirectoryException(String command) {
        super(command + ": not a directory");
    }
};
