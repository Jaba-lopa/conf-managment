package shell.errors;

public class InvalidOptionException extends Exception {

    public InvalidOptionException(String argument) {
        super("Invalid option " + argument);
    }

    public InvalidOptionException(String argument, String command) {
        super(command + ": invalid option " + argument);
    }
};
