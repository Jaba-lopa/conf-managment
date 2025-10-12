package shell.errors.detailed;

public class NoSuchDirectoryException extends DetailedCommandException {

    public NoSuchDirectoryException(String command, String message, String detail) {
        super(command,
                message.equals("")
                ? "no such directory"
                : message,
                detail
        );
    }
};
