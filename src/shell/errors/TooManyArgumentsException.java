package shell.errors;

public class TooManyArgumentsException extends Exception {

    public TooManyArgumentsException(String command) {
        super(command + ": too many arguments");
    }
};
