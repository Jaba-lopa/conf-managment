package shell.errors.detailed;

public class AlreadyExistException extends DetailedCommandException {

    public AlreadyExistException(String command, String message, String detail) {
        super(command,
                message.equals("")
                ? "file already exists"
                : message,
                detail
        );
    }
};
