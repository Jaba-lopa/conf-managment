package shell.fs;

public class VfsDirectory extends VfsEntry {

    public VfsDirectory(String absolutePath) {
        super(absolutePath, "root");
    }

    public VfsDirectory(String absolutePath, String owner) {
        super(absolutePath, owner);
    }

    @Override
    public boolean isDirectory() {
        return true;
    }
}
