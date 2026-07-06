package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;

import java.util.concurrent.ConcurrentHashMap;

public class PongHandler implements MessageHandler {

    private final Message clientMessage;

    public PongHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    public static final ConcurrentHashMap<Integer, Long> lastSeenMap = new ConcurrentHashMap<>();

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.PONG) {
            AppConfig.timestampedErrorPrint("PongHandler got wrong type.");
            return;
        }
        int sender = clientMessage.getSenderPort();
        lastSeenMap.put(sender, System.currentTimeMillis());
    }
}