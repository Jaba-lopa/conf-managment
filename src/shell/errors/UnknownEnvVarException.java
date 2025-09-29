package shell.errors;

public class UnknownEnvVarException extends RuntimeException {

    public UnknownEnvVarException(String envVar) {
        super("Unknown environment variable " + envVar);
    }

    public UnknownEnvVarException(String envVar, String command) {
        super(command + ": unknown environment variable " + envVar);
    }
};
