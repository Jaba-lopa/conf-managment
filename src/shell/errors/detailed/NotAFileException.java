package shell.errors.detailed;

public class NotAFileException extends DetailedCommandException {

    public NotAFileException(String command, String message, String detail) {
        super(command,
                message.equals("")
                ? "not a file"
                : message,
                detail
        );
    }
};
