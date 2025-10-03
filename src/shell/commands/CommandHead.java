package shell.commands;

import java.nio.charset.StandardCharsets;
import java.nio.file.NoSuchFileException;
import java.util.Base64;
import shell.Config;
import shell.VirtualFileSystem;
import shell.errors.NoSuchFileOrDirectoryException;
import shell.errors.NotAFileException;
import shell.errors.NotLoadedVFS;

public class CommandHead extends Command {

    private final Config config;

    public CommandHead(Config config) {
        this.config = config;
    }

    @Override
    public boolean execute(String[] args)
            throws NotLoadedVFS, NoSuchFileException, NotAFileException,
            NoSuchFileOrDirectoryException {

        VirtualFileSystem vfs = config.getVfs();
        if (vfs == null) {
            throw new NotLoadedVFS("head");
        }
        try {
            byte[] content = vfs.getFileContentByPath(args.length == 0 ? null : args[0]);

            boolean isBase64File = args[0].toLowerCase().endsWith(".b64");

            byte[] finalContent;

            if (isBase64File) {
                String base64String = new String(content, StandardCharsets.UTF_8);
                finalContent = Base64.getDecoder().decode(base64String);

            } else {
                finalContent = content;
            }

            String res = new String(finalContent, StandardCharsets.UTF_8);

            String[] array = res.split("\n");
            int i = 0;
            while (i < 10 && i < array.length) {
                System.out.println(array[i]);
                i++;
            }
            return true;

        } catch (NotAFileException e) {
            throw new NotAFileException("head");

        } catch (NoSuchFileOrDirectoryException e) {
            throw new NoSuchFileOrDirectoryException("head");
        }
    }
};
