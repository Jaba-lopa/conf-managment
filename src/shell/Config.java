package shell;

import java.nio.file.Path;
import java.nio.file.Paths;
import shell.fs.VirtualFileSystem;

public class Config {

    private final Path vfsPath;
    private final VirtualFileSystem vfs;
    private final Path scriptPath;

    private Config(Path vfsPath, Path scriptPath) {
        this.vfsPath = vfsPath;
        this.scriptPath = scriptPath;
        this.vfs = VirtualFileSystem.fromZipFile(vfsPath);
    }

    public static Config fromArgs(String[] args) {
        Path vfsPath = null;
        Path scriptPath = null;

        for (String arg : args) {
            if (arg.startsWith("--vfs=")) {
                vfsPath = arg.substring(6).trim().equals("")
                        ? null
                        : Paths.get(arg.substring(6));

            } else if (arg.startsWith("--script=")) {
                scriptPath = arg.substring(9).trim().equals("")
                        ? null
                        : Paths.get(arg.substring(9));
            }
        }

        return new Config(vfsPath, scriptPath);
    }

    // VFS
    public Path getVfsPath() {
        return vfsPath;
    }

    public VirtualFileSystem getVfs() {
        return vfs;
    }

    // Startup script
    public Path getScriptPath() {
        return scriptPath;
    }

    // Conf-dump
    public void dump() {
        System.out.println("VFS = " + (vfsPath == null ? "null" : vfsPath.toAbsolutePath().normalize()));
        System.out.println();
        System.out.println("STARTUP_SCRIPT = " + (scriptPath == null ? "null" : scriptPath.toAbsolutePath().normalize()));
        System.out.println();
    }
};
