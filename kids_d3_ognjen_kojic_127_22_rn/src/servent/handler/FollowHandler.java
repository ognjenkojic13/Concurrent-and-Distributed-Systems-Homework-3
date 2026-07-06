package servent.handler;

import app.AppConfig;
import app.FollowerState;
import servent.message.Message;
import servent.message.MessageType;

public class FollowHandler implements MessageHandler {

    private final Message clientMessage;

    public FollowHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.FOLLOW) {
            AppConfig.timestampedErrorPrint("FollowHandler received wrong type: " + clientMessage.getMessageType());
            return;
        }

        int requesterPort = clientMessage.getSenderPort();
        AppConfig.timestampedStandardPrint("Received FOLLOW message from port: " + requesterPort);

        FollowerState.receiveFollowRequest(requesterPort);
        AppConfig.timestampedStandardPrint("FollowerState updated: added pending follow request from port " + requesterPort);

        if (FollowerState.isPending(requesterPort)) {
            AppConfig.timestampedStandardPrint("Port " + requesterPort + " is now in pending follow requests.");
        } else {
            AppConfig.timestampedErrorPrint("Failed to add pending follow request from port: " + requesterPort);
        }
    }
}