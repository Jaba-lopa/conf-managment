package shell.fs;

public abstract class VfsEntry {

    private String absolutePath;
    private String owner;

    public VfsEntry(String absolutePath, String owner) {
        this.absolutePath = absolutePath;
        this.owner = owner;
    }

    public String getAbsolutePath() {
        return absolutePath;
    }

    public String getOwner() {
        return owner;
    }

    public void changeOwner(String newOwner) {
        this.owner = newOwner;
    }

    abstract public boolean isDirectory();
};
