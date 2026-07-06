package app;

import servent.message.util.MessageUtil;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ImageRepository {

    private static final Set<String> localFiles = Collections.synchronizedSet(new HashSet<>());
    private static final Map<Integer, byte[]> fileStorage = new ConcurrentHashMap<>();
    private static final Map<Integer, Boolean> fileVisibility = new ConcurrentHashMap<>();

    public static String getWorkingRoot() {
        return "working_root_" + AppConfig.myServentInfo.getListenerPort();
    }

    public static void initialize() {
        File root = new File(getWorkingRoot());
        if (!root.exists()) {
            root.mkdirs();
        }
    }

    public static boolean uploadFile(String sourcePathStr) {
        return uploadFile(sourcePathStr, true);
    }

    public static boolean uploadFile(String sourcePathStr, boolean isPublic) {
        Path sourcePath = Path.of(sourcePathStr);
        Path destPath = Path.of(getWorkingRoot(), sourcePath.getFileName().toString());

        try {
            Files.copy(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
            localFiles.add(sourcePath.getFileName().toString());

            int key = Math.abs(sourcePath.getFileName().toString().hashCode());
            byte[] fileData = Files.readAllBytes(destPath);
            fileStorage.put(key, fileData);
            fileVisibility.put(key, isPublic);

            AppConfig.timestampedStandardPrint("Uploaded file: " + sourcePath.getFileName());
            AppConfig.timestampedStandardPrint("Visibility set to " + (isPublic ? "PUBLIC." : "PRIVATE."));

            int myPort = AppConfig.myServentInfo.getListenerPort();
            AppConfig.chordState.putValue(key, myPort, isPublic);

            return true;
        } catch (IOException e) {
            AppConfig.timestampedErrorPrint("Failed to upload file: " + sourcePath + " → " + e.getMessage());
            return false;
        }
    }

    public static boolean removeFile(String fileName) {
        Path filePath = Path.of(getWorkingRoot(), fileName);
        if (Files.exists(filePath)) {
            try {
                Files.delete(filePath);
                localFiles.remove(fileName);

                int key = Math.abs(fileName.hashCode());
                fileStorage.remove(key);
                fileVisibility.remove(key);

                AppConfig.chordState.removeValue(key);
                AppConfig.timestampedStandardPrint("Removed file: " + fileName);
                return true;
            } catch (IOException e) {
                AppConfig.timestampedErrorPrint("Failed to remove file: " + fileName);
            }
        } else {
            AppConfig.timestampedErrorPrint("File not found: " + fileName);
        }
        return false;
    }

    public static Set<String> listFiles() {
        return new HashSet<>(localFiles);
    }

    public static byte[] getFile(int key) {
        return fileStorage.get(key);
    }

    public static boolean isPublic(int key) {
        return fileVisibility.getOrDefault(key, false);
    }

    public static void putFile(int key, byte[] fileData, String filename) {
        fileStorage.put(key, fileData);
        localFiles.add(filename);
        saveFileLocally(filename, fileData);
    }

    public static void saveFileLocally(String filename, byte[] fileData) {
        try {
            File dir = new File(getWorkingRoot());
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File outFile = new File(dir, filename);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(fileData);
            }
            AppConfig.timestampedStandardPrint("File saved locally: " + outFile.getAbsolutePath());
        } catch (IOException e) {
            AppConfig.timestampedErrorPrint("Error saving file: " + filename + " → " + e.getMessage());
        }
    }
}