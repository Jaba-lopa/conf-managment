package shell.fs;

public class VfsFile extends VfsEntry {

    private byte[] content;

    public VfsFile(String absolutePath, byte[] content) {
        super(absolutePath, "root");
        this.content = content;
    }

    public VfsFile(String absolutePath, byte[] content, String owner) {
        super(absolutePath, owner);
        this.content = content;
    }

    public byte[] getContent() {
        return content;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }
}
