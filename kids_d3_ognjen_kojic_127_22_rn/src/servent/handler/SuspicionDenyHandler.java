package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.SuspicionDenyMessage;
import servent.PingManager;

public class SuspicionDenyHandler implements MessageHandler {
    private final Message clientMessage;

    public SuspicionDenyHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.SUSPICION_DENY) return;

        SuspicionDenyMessage denyMsg = (SuspicionDenyMessage) clientMessage;
        int suspectedPort = denyMsg.getSuspectedPort();

        PingManager.denySuspicion(suspectedPort);

        AppConfig.timestampedStandardPrint("Received DENY for suspected port: " + suspectedPort);
    }
}
