package shell.errors;

public class UnknownCommandException extends RuntimeException {

    public UnknownCommandException(String command) {
        super("Неизвестная команда " + command);
    }
};
