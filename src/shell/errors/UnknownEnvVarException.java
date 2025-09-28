package shell.errors;

public class UnknownEnvVarException extends RuntimeException {

    public UnknownEnvVarException(String envVar) {
        super("Unknown environment variable " + envVar);
    }
};
