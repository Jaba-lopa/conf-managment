package shell.commands;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import shell.Config;
import shell.errors.detailed.NoSuchFileOrDirectoryException;
import shell.errors.detailed.NotAFileException;
import shell.errors.simple.InvalidOptionException;
import shell.errors.simple.NotLoadedVFS;
import shell.fs.VirtualFileSystem;

public class CommandHead extends Command {

    private final Config config;

    public CommandHead(Config config) {
        this.config = config;
    }

    @Override
    public boolean execute(String[] args)
            throws NotLoadedVFS, NotAFileException, NoSuchFileOrDirectoryException,
            InvalidOptionException {

        if (config.getVfs() == null) {
            throw new NotLoadedVFS("head", "");
        }

        if (args.length != 1) {
            throw new InvalidOptionException("head", "invalid option: file path excepted");
        }

        try {
            printFileContentByPath(args[0]);
            return true;

        } catch (NotAFileException e) {
            throw new NotAFileException("head", "", e.getDetail());

        } catch (NoSuchFileOrDirectoryException e) {
            throw new NoSuchFileOrDirectoryException("head", "", e.getDetail());

        }
    }

    private void printFileContentByPath(String path)
            throws NotAFileException, NoSuchFileOrDirectoryException {

        VirtualFileSystem vfs = config.getVfs();
        byte[] content = vfs.getFileContentByPath(path);

        boolean isBase64File = path.toLowerCase().endsWith(".b64");

        byte[] finalContent;

        if (isBase64File) {
            String base64String = new String(content, StandardCharsets.UTF_8);
            finalContent = Base64.getDecoder().decode(base64String);

        } else {
            finalContent = content;
        }

        String res = new String(finalContent, StandardCharsets.UTF_8)
                .replace("\r\n", "\n")
                .replace("\r", "\n");

        String[] array = res.split("\n");
        int i = 0;
        while (i < 10 && i < array.length) {
            System.out.println(array[i]);
            i++;
        }
    }
};
