package shell.errors;

public class SimpleCommandException extends Exception {
    protected final String command;
    
    public SimpleCommandException(String command, String message) {
        super(message);
        this.command = command;
    }

    @Override
    public String toString() {
        return command + ": " + getMessage();
    }
};