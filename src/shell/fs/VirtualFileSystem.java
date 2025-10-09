package shell.fs;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import shell.errors.detailed.*;

public class VirtualFileSystem {

    private final String zipPath;

    private final Map<String, VfsEntry> directoryTree = new HashMap<>();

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
            System.err.println(ioe.getMessage());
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
                    directoryTree.put(filePath, new VfsDirectory(filePath));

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
                    return entry.getValue().isDirectory() ? target + "/" : target;
                })
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> listDirectoryLong(String path) {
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
                    VfsEntry vfsEntry = entry.getValue();
                    String owner = vfsEntry.getOwner();
                    String type = vfsEntry.isDirectory() ? "Directory" : "File";
                    String vfsName = entry.getKey().substring(normalized.length());
                    return "%12s  %-9s  %s".formatted(owner, type, entry.getValue().isDirectory() ? vfsName + "/" : vfsName);
                })
                .sorted(Comparator.comparing(record -> {
                    String[] parts = record.trim().split("\\s+");
                    return parts.length == 3 ? parts[2] : record;
                }))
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
            throw new NoSuchDirectoryException("", "", targetPath);
        }

        if (directoryTree.get(targetPath).isDirectory()) {
            currentPath = targetPath;

        } else {
            throw new NotADirectoryException("", "", targetPath);
        }
    }

    public String getFileByPath(String path)
            throws NotAFileException, NoSuchFileOrDirectoryException {
        if (path == null) {
            path = currentPath;
        }
        String normalized = getAbsoluteNormalizedPath(path);

        if (!directoryTree.containsKey(normalized)) {
            throw new NoSuchFileOrDirectoryException("", "", normalized);
        }

        if (directoryTree.get(normalized).isDirectory()) {
            throw new NotAFileException("", "", normalized);
        }

        return normalized;
    }

    public byte[] getFileContentByPath(String path)
            throws NotAFileException, NotAFileException,
            NoSuchFileOrDirectoryException {

        String absPath = getFileByPath(path);

        return ((VfsFile) directoryTree.get(absPath)).getContent();
    }

    public void changeOwnerByPath(String newOwner, String path)
            throws NoSuchFileOrDirectoryException {

        if (newOwner.length() < 1) {
            return;
        }

        String normalized = getAbsoluteNormalizedPath(path);

        if (!directoryTree.containsKey(normalized)) {
            throw new NoSuchFileOrDirectoryException("", "", normalized);
        }

        directoryTree.get(normalized).changeOwner(newOwner);
    }

    public void createDirectory(String path) throws AlreadyExistException, NoSuchDirectoryException {
        String normalize = getAbsoluteNormalizedPath(path);

        if (normalize.equals("/") || directoryTree.containsKey(normalize)) {
            throw new AlreadyExistException("", "", normalize);
        }

        if (!parentExists(normalize)) {
            throw new NoSuchDirectoryException("", "", getAbsParentByPath(normalize));
        }

        directoryTree.put(normalize, new VfsDirectory(normalize));
    }

    // Вспомогательные методы
    private void validateZipPath(Path zipPath) throws NoSuchFileException {
        if (!Files.exists(zipPath)) {
            throw new NoSuchFileException("vfs not loaded: " + zipPath.toString());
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
        directoryTree.put(filePath, new VfsFile(filePath, content));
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

    private String getAbsParentByPath(String normalized) {
        int index = normalized.lastIndexOf("/");

        if (index == -1 || index == 0) {
            return "/";
        }

        String parent = normalized.substring(0, index);

        return parent;
    }

    private boolean parentExists(String normalized) {
        int index = normalized.lastIndexOf("/");

        if (index == -1) {
            return false;
        }

        String parent = index == 0 ? "/" : normalized.substring(0, index);

        return parent.equals("/") || directoryTree.containsKey(parent);
    }
}
