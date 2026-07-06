package app;

import app.AppConfig;
import app.ImageRepository;
import servent.message.DHTBackupMessage;
import servent.message.FileBackupMessage;
import servent.message.util.MessageUtil;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class BackupManager {

    public static void sendFileBackup(int receiverPort) {
        Set<String> files = ImageRepository.listFiles();
        StringBuilder content = new StringBuilder();
        for (String f : files) {
            content.append(f).append(",");
        }
        if (!files.isEmpty()) {
            content.setLength(content.length() - 1); // remove last comma
        }

        FileBackupMessage msg = new FileBackupMessage(
                AppConfig.myServentInfo.getListenerPort(),
                receiverPort,
                content.toString()
        );
        MessageUtil.sendMessage(msg);
    }

    public static void sendDHTBackup(int receiverPort) {
        Map<Integer, Integer> localValues = AppConfig.chordState.getValueMap();
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : localValues.entrySet()) {
            sb.append(entry.getKey()).append(":").append(entry.getValue()).append(",");
        }
        if (!localValues.isEmpty()) {
            sb.setLength(sb.length() - 1);
        }

        DHTBackupMessage dhtMsg = new DHTBackupMessage(
                AppConfig.myServentInfo.getListenerPort(),
                receiverPort,
                sb.toString()
        );
        MessageUtil.sendMessage(dhtMsg);
    }

    public static void sendFileBackup() {
        for (ServentInfo si : AppConfig.chordState.getSuccessorTable()) {
            if (si != null) {
                sendFileBackup(si.getListenerPort());
            }
        }
    }

    public static void sendDHTBackup() {
        for (ServentInfo si : AppConfig.chordState.getSuccessorTable()) {
            if (si != null) {
                sendDHTBackup(si.getListenerPort());
            }
        }
    }

    public static Map<Integer, Integer> parseDHT(String raw) {
        Map<Integer, Integer> result = new HashMap<>();
        if (raw == null || raw.isBlank()) return result;
        String[] entries = raw.split(",");
        for (String entry : entries) {
            String[] kv = entry.split(":");
            if (kv.length == 2) {
                try {
                    result.put(Integer.parseInt(kv[0]), Integer.parseInt(kv[1]));
                } catch (NumberFormatException ignored) {}
            }
        }
        return result;
    }

    public static void applyFileBackup(String rawList) {
        if (rawList == null || rawList.isBlank()) return;
        String[] filenames = rawList.split(",");
        for (String name : filenames) {
            File f = new File(ImageRepository.getWorkingRoot(), name);
            if (!f.exists()) {
                try {
                    boolean created = f.createNewFile();
                    if (created) {
                        AppConfig.timestampedStandardPrint("Created backup file: " + name);
                    }
                } catch (Exception e) {
                    AppConfig.timestampedErrorPrint("Failed to create backup file: " + name);
                }
            }
        }
    }
}