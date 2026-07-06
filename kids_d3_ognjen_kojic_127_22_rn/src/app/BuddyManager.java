package app;

import mutex.SimpleMutex;
import servent.message.RecoveryMessage;
import servent.message.util.MessageUtil;

import java.util.HashMap;
import java.util.Map;

public class BuddyManager {
    private static final Map<Integer, Map<Integer, Integer>> backups = new HashMap<>();
    private static final SimpleMutex mutex = new SimpleMutex();

    public static void backupFrom(int port, Map<Integer, Integer> data) {
        try {
            mutex.lockBlocking();
            backups.put(port, new HashMap<>(data));
            AppConfig.timestampedStandardPrint("Backup received from port " + port + ": " + data);
            AppConfig.timestampedStandardPrint("Current backups stored for ports: " + backups.keySet());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            AppConfig.timestampedErrorPrint("BackupFrom interrupted");
        } finally {
            mutex.unlock();
        }
    }

    public static void recoverFromBuddy(int failedPort) {
        try {
            mutex.lockBlocking();
            Map<Integer, Integer> data = backups.get(failedPort);
            if (data == null || data.isEmpty()) {
                AppConfig.timestampedErrorPrint("No backup found for failed port: " + failedPort);
                AppConfig.timestampedStandardPrint("Currently stored backups: " + backups);
                return;
            }

            AppConfig.timestampedStandardPrint("Recovery initiated for failed port " + failedPort + " with data: " + data);
            RecoveryMessage msg = new RecoveryMessage(
                    AppConfig.myServentInfo.getListenerPort(),
                    AppConfig.myServentInfo.getListenerPort(),
                    data);
            MessageUtil.sendMessage(msg);
            AppConfig.timestampedStandardPrint("RecoveryMessage sent to self with backup data from port " + failedPort);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            AppConfig.timestampedErrorPrint("RecoverFromBuddy interrupted");
        } finally {
            mutex.unlock();
        }
    }

    public static void printAllBackups() {
        try {
            mutex.lockBlocking();
            AppConfig.timestampedStandardPrint("Current backups:");
            for (Map.Entry<Integer, Map<Integer, Integer>> entry : backups.entrySet()) {
                AppConfig.timestampedStandardPrint(" - Port " + entry.getKey() + ": " + entry.getValue());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            AppConfig.timestampedErrorPrint("PrintAllBackups interrupted");
        } finally {
            mutex.unlock();
        }
    }
}