package shell.errors.detailed;

public class UnknownEnvVarException extends DetailedCommandException {

    public UnknownEnvVarException(String command, String message, String detail) {
        super(command,
                message.equals("")
                ? "unknown environment variable"
                : message,
                detail
        );
    }
};
