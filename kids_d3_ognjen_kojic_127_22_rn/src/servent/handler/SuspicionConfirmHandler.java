package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.SuspicionConfirmMessage;
import servent.PingManager;



public class SuspicionConfirmHandler implements MessageHandler {
    private final Message clientMessage;

    public SuspicionConfirmHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.SUSPICION_CONFIRM) return;

        SuspicionConfirmMessage confirmMsg = (SuspicionConfirmMessage) clientMessage;
        int suspectedPort = confirmMsg.getSuspectedPort();

        PingManager.confirmSuspicion(suspectedPort);

        AppConfig.timestampedStandardPrint("Received CONFIRMATION for suspected port: " + suspectedPort);
    }
}