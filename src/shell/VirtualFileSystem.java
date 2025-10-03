package shell;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import shell.errors.NoSuchDirectoryException;
import shell.errors.NoSuchFileOrDirectoryException;
import shell.errors.NotADirectoryException;
import shell.errors.NotAFileException;

public class VirtualFileSystem {

    private final String zipPath;
    private final Map<String, byte[]> files = new HashMap<>();
    private final Map<String, Boolean> directoryTree = new HashMap<>();
    private String currentPath = "/";

    private VirtualFileSystem(Path zipPath) throws IOException {
        loadZip(zipPath);
        this.zipPath = zipPath.toString();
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
                        zipEntry.getName(), getNameWithoutExtension(zipPath));

                if (zipEntry.isDirectory()) {
                    directoryTree.put(filePath, true);

                } else {
                    byte[] content = readFileContent(zis);
                    registerFile(filePath, content);
                }
                zis.closeEntry();
            }
        }
    }

    public String getZipPath() {
        return zipPath;
    }

    public String getCurrentPath() {
        return currentPath;
    }

    public List<String> listDirectory(String path) {
        if (path == null) {
            path = currentPath;
        }

        String normalizedPath = path; // путь должен оканчиваться слэшем
        if (!normalizedPath.endsWith("/")) {
            normalizedPath += "/";
        }

        String normalized = normalizedPath;

        return directoryTree.entrySet().stream()
                .filter(entry -> {
                    String key = entry.getKey();
                    return key.startsWith(normalized)
                            && key.substring(normalized.length()).indexOf('/') == -1;
                })
                .map(entry -> {
                    String target = entry.getKey().substring(normalized.length());
                    boolean isDir = entry.getValue();
                    return isDir ? target + "/" : target;
                })
                .sorted()
                .collect(Collectors.toList());
    }

    public void changeCurrentPath(String path)
            throws NotADirectoryException, NoSuchDirectoryException {
        if (path == null || path.trim().isEmpty()) {
            return;
        }

        String targetPath = getAbsoluteNormalizedPath(path);

        if ("/".equals(targetPath)) {
            currentPath = "/";
            return;
        }

        if (directoryTree.get(targetPath) == null) {
            throw new NoSuchDirectoryException();
        }

        if (directoryTree.get(targetPath)) {
            currentPath = targetPath;

        } else {
            throw new NotADirectoryException();
        }
    }

    public String getFileByPath(String path)
            throws NoSuchFileException, NotAFileException, NoSuchFileOrDirectoryException {
        if (path == null) {
            path = currentPath;
        }
        String normalized = getAbsoluteNormalizedPath(path);

        if (directoryTree.get(normalized) == null) {
            throw new NoSuchFileOrDirectoryException();
        }

        if (directoryTree.get(normalized) == true) {
            throw new NotAFileException();
        }

        return normalized;
    }

    public byte[] getFileContentByPath(String path)
            throws NoSuchFileException, NotAFileException, NotAFileException,
            NoSuchFileOrDirectoryException {

        String absPath = getFileByPath(path);
        return files.get(absPath);
    }

    // Вспомогательные методы
    private void validateZipPath(Path zipPath) throws IOException {
        if (!Files.exists(zipPath)) {
            throw new FileNotFoundException("VFS not found " + zipPath.toString());
        }
    }

    private String getNameWithoutExtension(Path path) {
        String fileName = path.getFileName().toString();

        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(0, dotIndex);
        }
        return fileName;
    }

    private String normalizeEntyPath(String filePath, String zipName) {
        String path = filePath;

        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }
        if (path.startsWith(zipName)) {
            path = path.replace(zipName + "/", "/");
        }

        return path;
    }

    private void registerFile(String filePath, byte[] content) {
        files.put(filePath, content);
        directoryTree.put(filePath, false);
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

    private String getAbsoluteNormalizedPath(String path) {
        if (path.startsWith("/")) {
            return normalizeNewCurrentPath(path);
        }

        String basePath = currentPath.equals("/") ? "" : currentPath;
        return normalizeNewCurrentPath(basePath + "/" + path);
    }

    private String normalizeNewCurrentPath(String path) {
        path = path.replaceAll("/+", "/");
        // Обрабатываем . и ..
        Deque<String> stack = new ArrayDeque<>();
        String[] parts = path.split("/");

        for (String part : parts) {
            if (part.isEmpty() || ".".equals(part)) {
                continue;

            } else if ("..".equals(part)) {
                if (!stack.isEmpty()) {
                    stack.pop();
                }

            } else {
                stack.push(part);
            }
        }

        if (stack.isEmpty()) {
            return "/";
        }

        StringBuilder result = new StringBuilder();
        while (!stack.isEmpty()) {
            result.insert(0, "/" + stack.pop());
        }

        return result.toString();
    }
}
