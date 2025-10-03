package shell.errors;

public class NotLoadedVFS extends Exception {

    public NotLoadedVFS() {
        super("VFS is not loaded");
    }

    public NotLoadedVFS(String command) {
        super(command + ": VFS is not loaded");
    }
};
