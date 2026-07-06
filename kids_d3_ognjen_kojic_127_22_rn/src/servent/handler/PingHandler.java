package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.PongMessage;
import servent.message.util.MessageUtil;

public class PingHandler implements MessageHandler {

    private final Message clientMessage;

    public PingHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.PING) {
            AppConfig.timestampedErrorPrint("PingHandler got wrong type: " + clientMessage.getMessageType());
            return;
        }

        int senderPort = clientMessage.getSenderPort();
        AppConfig.timestampedStandardPrint("PING received from " + senderPort);

        PongMessage pong = new PongMessage(AppConfig.myServentInfo.getListenerPort(), senderPort);
        MessageUtil.sendMessage(pong);

        AppConfig.timestampedStandardPrint("PONG sent to " + senderPort);
    }
}