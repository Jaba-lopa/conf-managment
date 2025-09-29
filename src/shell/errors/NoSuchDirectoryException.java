package shell.errors;

public class NoSuchDirectoryException extends Exception {

    public NoSuchDirectoryException() {
        super("No such directory");
    }

    public NoSuchDirectoryException(String command) {
        super(command + ": no such directory");
    }
};
