package servent.handler;

import app.AppConfig;
import servent.message.Message;

public class TellListHandler implements MessageHandler {

    private final Message clientMessage;

    public TellListHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        AppConfig.timestampedStandardPrint("Files at node " + clientMessage.getSenderPort() + ":\n" + clientMessage.getMessageText());
    }
}