package shell.errors.detailed;

public class NotADirectoryException extends DetailedCommandException {

    public NotADirectoryException(String command, String message, String detail) {
        super(command,
                message.equals("")
                ? "not a directory"
                : message,
                detail
        );
    }
};
