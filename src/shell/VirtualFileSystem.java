package shell;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class VirtualFileSystem {

    private final Map<String, byte[]> files = new HashMap<>();
    private final Map<String, Boolean> isDirectory = new HashMap<>();

    private VirtualFileSystem(Path zipPath) throws IOException {
        loadZip(zipPath);
    }

    public static VirtualFileSystem fromZipFile(Path zipPath) {
        if (zipPath == null || zipPath.toString().trim().isEmpty()) {
            return null;
        }

        try {
            VirtualFileSystem virtualFileSystem = new VirtualFileSystem(zipPath);
            System.out.println("VFS is loaded " + zipPath);
            return virtualFileSystem;

        } catch (IOException ioe) {
            System.out.println(ioe.getMessage());
            return null;
        }
    }

    private void loadZip(Path zipPath) throws IOException {
        validateZipPath(zipPath);

        try (ZipInputStream zis = new ZipInputStream(
                new FileInputStream(zipPath.toString()), StandardCharsets.UTF_8)) {

            ZipEntry zipEntry;
            while ((zipEntry = zis.getNextEntry()) != null) {

                String filePath = normalizeEntyPath(
                        zipEntry.getName());

                if (zipEntry.isDirectory()) {
                    isDirectory.put(filePath, true);

                } else {
                    byte[] content = readFileContent(zis);
                    registerFile(filePath, content);
                }
                zis.closeEntry();
            }
        }
    }

    private void validateZipPath(Path zipPath) throws IOException {
        if (!Files.exists(zipPath)) {
            throw new FileNotFoundException("VFS not found " + zipPath.toString());
        }
    }

    private String normalizeEntyPath(String filePath) {
        String path = filePath;

        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private void registerFile(String filePath, byte[] content) {
        files.put(filePath, content);
        isDirectory.put(filePath, false);
    }

    private byte[] readFileContent(ZipInputStream zis) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        byte[] buffer = new byte[8192];
        int lenBytes;

        while ((lenBytes = zis.read(buffer)) > 0) {
            baos.write(buffer, 0, lenBytes);
        }

        return baos.toByteArray();
    }
}
