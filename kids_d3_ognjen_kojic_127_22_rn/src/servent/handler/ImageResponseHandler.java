package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;

public class ImageResponseHandler implements MessageHandler {

    private final Message clientMessage;

    public ImageResponseHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.IMAGE_RESPONSE) {
            AppConfig.timestampedErrorPrint("ImageResponseHandler got wrong type.");
            return;
        }

        AppConfig.timestampedStandardPrint("Remote file list: " + clientMessage.getMessageText());
    }
}