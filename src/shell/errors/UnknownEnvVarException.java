package shell.errors;

public class UnknownEnvVarException extends RuntimeException {

    public UnknownEnvVarException(String envVar) {
        super("Неизвестная переменная " + envVar);
    }
};
