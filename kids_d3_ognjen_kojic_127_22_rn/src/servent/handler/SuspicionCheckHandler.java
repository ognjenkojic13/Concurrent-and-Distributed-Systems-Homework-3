package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.SuspicionCheckMessage;
import servent.message.SuspicionConfirmMessage;
import servent.message.SuspicionDenyMessage;
import servent.message.util.MessageUtil;
import servent.PingManager;

public class SuspicionCheckHandler implements MessageHandler {
    private final Message clientMessage;

    public SuspicionCheckHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.SUSPICION_CHECK) return;

        SuspicionCheckMessage msg = (SuspicionCheckMessage) clientMessage;
        int suspectedPort = msg.getSuspectedPort();

        AppConfig.timestampedStandardPrint("Received SUSPICION_CHECK for port " + suspectedPort + " from " + msg.getSenderPort());

        boolean isAlive = PingManager.isPortAlive(suspectedPort);

        Message response;
        if (isAlive) {
            response = new SuspicionDenyMessage(AppConfig.myServentInfo.getListenerPort(),
                    msg.getSenderPort(),
                    suspectedPort);
        } else {
            response = new SuspicionConfirmMessage(AppConfig.myServentInfo.getListenerPort(),
                    msg.getSenderPort(),
                    suspectedPort);
        }

        MessageUtil.sendMessage(response);
        AppConfig.timestampedStandardPrint("Responded to SUSPICION_CHECK for port " + suspectedPort + " with " +
                (isAlive ? "DENY" : "CONFIRM"));
    }
}