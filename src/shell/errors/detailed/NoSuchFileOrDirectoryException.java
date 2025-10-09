package shell.errors.detailed;

public class NoSuchFileOrDirectoryException extends DetailedCommandException {

    public NoSuchFileOrDirectoryException(String command, String message, String detail) {
        super(command,
                message.equals("")
                ? "no such file or directory"
                : message,
                detail
        );
    }
};
