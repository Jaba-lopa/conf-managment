package shell.errors;

public class NoSuchFileOrDirectoryException extends Exception {

    public NoSuchFileOrDirectoryException() {
        super("No such file or directory");
    }

    public NoSuchFileOrDirectoryException(String command) {
        super(command + ": no such file or directory");
    }
};
