package mutex;

import app.AppConfig;
import servent.message.TokenMessage;
import servent.message.TokenRequestMessage;
import servent.message.util.MessageUtil;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class SuzukiKasamiMutex {

    private static SuzukiKasamiMutex instance = null;

    private final Map<Integer, Integer> RN;
    private final Queue<Integer> requestQueue;
    private Token token;
    private boolean hasToken;
    private final AtomicBoolean locked;

    private SuzukiKasamiMutex() {
        this.RN = new HashMap<>();
        this.requestQueue = new LinkedList<>();
        this.locked = new AtomicBoolean(false);
        this.hasToken = AppConfig.myServentInfo.getListenerPort() == AppConfig.BOOTSTRAP_PORT;

        int count = AppConfig.SERVENT_COUNT;
        for (int i = 0; i < count; i++) {
            RN.put(i, 0);
        }

        if (hasToken) {
            token = new Token(count);
        }
    }

    public static synchronized SuzukiKasamiMutex getInstance() {
        if (instance == null) {
            instance = new SuzukiKasamiMutex();
        }
        return instance;
    }

    public void lock() {
        int myId = AppConfig.myServentInfo.getChordId();
        RN.put(myId, RN.get(myId) + 1);

        if (!hasToken) {
            AppConfig.timestampedStandardPrint("Waiting to acquire token...");

            try {
                Thread.sleep(4000);
            } catch (InterruptedException ignored) {}

            for (int i = 0; i < AppConfig.SERVENT_COUNT; i++) {
                if (i != myId) {
                    int targetPort = AppConfig.getPortForChordId(i);
                    if (targetPort == -1) {
                        AppConfig.timestampedErrorPrint("Cannot find port for chordId=" + i + " – skipping request.");
                        continue;
                    }
                    AppConfig.timestampedStandardPrint("Sending TOKEN_REQUEST to port " + targetPort + " (id=" + i + ")");
                    MessageUtil.sendMessage(new TokenRequestMessage(
                            AppConfig.myServentInfo.getListenerPort(),
                            targetPort,
                            myId,
                            RN.get(myId)
                    ));
                }
            }

            while (!hasToken) {
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            }
        }

        AppConfig.timestampedStandardPrint("Token acquired.");
        locked.set(true);
    }

    public void unlock() {
        int myId = AppConfig.myServentInfo.getChordId();
        token.getLN().put(myId, RN.get(myId));

        for (int i = 0; i < AppConfig.SERVENT_COUNT; i++) {
            if (i != myId && RN.get(i) > token.getLN().get(i)) {
                requestQueue.add(i);
            }
        }

        if (!requestQueue.isEmpty()) {
            int nextId = requestQueue.poll();
            int targetPort = AppConfig.getPortForChordId(nextId);
            if (targetPort != -1) {
                AppConfig.timestampedStandardPrint("Sending TOKEN to id=" + nextId + " (port " + targetPort + ")");
                MessageUtil.sendMessage(new TokenMessage(
                        AppConfig.myServentInfo.getListenerPort(),
                        targetPort,
                        token
                ));
                hasToken = false;
            } else {
                AppConfig.timestampedErrorPrint("Cannot send TOKEN to id=" + nextId + " – unknown port.");
            }
        }

        locked.set(false);
    }

    public void receiveRequest(int senderId, int reqNum) {
        RN.put(senderId, Math.max(RN.get(senderId), reqNum));

        if (hasToken && !locked.get() && RN.get(senderId) > token.getLN().get(senderId)) {
            int targetPort = AppConfig.getPortForChordId(senderId);
            if (targetPort != -1) {
                AppConfig.timestampedStandardPrint("Sending TOKEN to " + targetPort + " (id=" + senderId + ")");
                MessageUtil.sendMessage(new TokenMessage(
                        AppConfig.myServentInfo.getListenerPort(),
                        targetPort,
                        token
                ));
                hasToken = false;
            } else {
                AppConfig.timestampedErrorPrint("Cannot forward TOKEN to senderId=" + senderId + " – port unknown.");
            }
        }
    }

    public void receiveToken(Token token) {
        this.token = token;
        this.hasToken = true;
        AppConfig.timestampedStandardPrint("Token received.");
    }
}