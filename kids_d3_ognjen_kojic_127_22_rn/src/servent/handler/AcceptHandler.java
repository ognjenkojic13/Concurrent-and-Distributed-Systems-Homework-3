package servent.handler;

import app.AppConfig;
import app.FollowerState;
import servent.message.Message;
import servent.message.MessageType;

public class AcceptHandler implements MessageHandler {

    private final Message clientMessage;

    public AcceptHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.ACCEPT) {
            AppConfig.timestampedErrorPrint("AcceptHandler received wrong type: " + clientMessage.getMessageType());
            return;
        }

        int port = clientMessage.getSenderPort();
        AppConfig.timestampedStandardPrint("Received ACCEPT message from port: " + port);

        FollowerState.acceptRequest(port);
        AppConfig.timestampedStandardPrint("FollowerState updated: accepted follow request from port " + port);

        if (FollowerState.isAccepted(port)) {
            AppConfig.timestampedStandardPrint("You are now following port: " + port);
        } else {
            AppConfig.timestampedErrorPrint("Failed to accept follow request from port: " + port);
        }
    }
}