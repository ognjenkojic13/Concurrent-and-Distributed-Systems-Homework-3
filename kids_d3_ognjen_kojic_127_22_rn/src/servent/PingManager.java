package servent;

import app.AppConfig;
import app.BuddyManager;
import app.ServentInfo;
import servent.handler.PongHandler;
import servent.message.PingMessage;
import servent.message.SuspicionCheckMessage;
import servent.message.util.MessageUtil;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class PingManager implements Runnable {

    private static final int PING_INTERVAL = 25000;
    public static final int SOFT_TIMEOUT = 4000;
    public static final int HARD_TIMEOUT = 10000;

    private final Set<Integer> failedPorts = new HashSet<>();
    private final Map<Integer, Long> lastPingTimes = new HashMap<>();

    private final Map<Integer, Long> suspectedNodes = new HashMap<>();

    public static final Set<Integer> confirmedSuspicions = ConcurrentHashMap.newKeySet();
    public static final Set<Integer> deniedSuspicions = ConcurrentHashMap.newKeySet();

    public static boolean isPortAlive(int port) {
        Long lastSeen = PongHandler.lastSeenMap.get(port);
        if (lastSeen == null) return false;
        return (System.currentTimeMillis() - lastSeen) < HARD_TIMEOUT;
    }

    public static void confirmSuspicion(int port) {
        confirmedSuspicions.add(port);
        deniedSuspicions.remove(port);
        AppConfig.timestampedStandardPrint("PingManager: Suspicion CONFIRMED for port " + port);
    }

    public static void denySuspicion(int port) {
        deniedSuspicions.add(port);
        confirmedSuspicions.remove(port);
        AppConfig.timestampedStandardPrint("PingManager: Suspicion DENIED for port " + port);
    }

    @Override
    public void run() {
        while (true) {
            long now = System.currentTimeMillis();

            for (ServentInfo neighbor : AppConfig.chordState.getSuccessorTable()) {
                if (neighbor == null) continue;
                int port = neighbor.getListenerPort();

                if (failedPorts.contains(port)) continue;

                Long lastPing = lastPingTimes.get(port);
                if (lastPing == null || now - lastPing >= PING_INTERVAL) {
                    MessageUtil.sendMessage(new PingMessage(AppConfig.myServentInfo.getListenerPort(), port));
                    AppConfig.timestampedStandardPrint("Sent PING to " + port);
                    lastPingTimes.put(port, now);
                } else {
                    AppConfig.timestampedStandardPrint("Skipping PING to " + port + " (sent recently)");
                }
            }

            try {
                Thread.sleep(5000);
            } catch (InterruptedException ignored) {}

            now = System.currentTimeMillis();

            for (ServentInfo neighbor : AppConfig.chordState.getSuccessorTable()) {
                if (neighbor == null) continue;

                int port = neighbor.getListenerPort();
                Long lastSeen = PongHandler.lastSeenMap.get(port);

                if (lastSeen == null) {
                    AppConfig.timestampedStandardPrint("Waiting for first pong from port " + port + ", skipping failure detection for now.");
                    continue;
                }

                long timeSinceLastSeen = now - lastSeen;

                if (timeSinceLastSeen > SOFT_TIMEOUT && !suspectedNodes.containsKey(port) && !failedPorts.contains(port)) {
                    AppConfig.timestampedErrorPrint("Port " + port + " marked as SUSPECTED (soft timeout).");
                    suspectedNodes.put(port, now);

                    ServentInfo buddy = AppConfig.chordState.getBuddyForPort(port);
                    if (buddy != null) {
                        AppConfig.timestampedStandardPrint("Sending SUSPICION_CHECK to buddy " + buddy.getListenerPort() + " for port " + port);
                        SuspicionCheckMessage suspicionCheckMessage = new SuspicionCheckMessage(
                                AppConfig.myServentInfo.getListenerPort(),
                                buddy.getListenerPort(),
                                port
                        );
                        MessageUtil.sendMessage(suspicionCheckMessage);
                    } else {
                        AppConfig.timestampedErrorPrint("No buddy found to confirm suspicion for port " + port);
                    }
                }

                if (suspectedNodes.containsKey(port)) {
                    long suspectedSince = suspectedNodes.get(port);

                    if (timeSinceLastSeen > HARD_TIMEOUT && confirmedSuspicions.contains(port)) {
                        AppConfig.timestampedErrorPrint("[FAILURE DETECTED] Port " + port + " exceeded hard timeout and confirmed dead.");
                        failedPorts.add(port);
                        suspectedNodes.remove(port);
                        confirmedSuspicions.remove(port);
                        deniedSuspicions.remove(port);

                        AppConfig.chordState.removeNeighbor(port);

                        if (AppConfig.chordState.getSuccessorTable()[0] == null) {
                            AppConfig.timestampedErrorPrint("Skipping updateSuccessorTable: allNodeInfo is empty after removal of " + port);
                            ServentInfo fallback = AppConfig.chordState.getFirstAliveSuccessor(failedPorts);
                            if (fallback != null) {
                                AppConfig.timestampedStandardPrint("Fallback successor: " + fallback.getListenerPort());
                                AppConfig.chordState.addNodes(Collections.singletonList(fallback));
                            } else {
                                AppConfig.timestampedErrorPrint("No fallback node available. Network might be partitioned.");
                            }
                        }

                        BuddyManager.recoverFromBuddy(port);
                    }
                }
            }
        }
    }
}