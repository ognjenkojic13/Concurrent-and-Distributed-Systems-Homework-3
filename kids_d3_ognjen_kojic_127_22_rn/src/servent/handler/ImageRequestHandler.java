package servent.handler;

import app.AppConfig;
import app.FollowerState;
import servent.message.ImageResponseMessage;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.util.MessageUtil;

import java.io.File;
import java.util.Arrays;
import java.util.stream.Collectors;

public class ImageRequestHandler implements MessageHandler {

    private final Message clientMessage;

    public ImageRequestHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.IMAGE_REQUEST) {
            AppConfig.timestampedErrorPrint("ImageRequestHandler got wrong message type.");
            return;
        }

        int requesterPort = clientMessage.getSenderPort();
        if (!FollowerState.canAccess(requesterPort)) {
            AppConfig.timestampedStandardPrint("Access denied for: " + requesterPort);
            return;
        }

        File dir = new File("working_root_" + AppConfig.myServentInfo.getListenerPort());
        String[] files = dir.list((f, name) -> !name.startsWith("."));
        String list = (files == null) ? "<empty>" : Arrays.stream(files).collect(Collectors.joining(", "));

        ImageResponseMessage response = new ImageResponseMessage(
                AppConfig.myServentInfo.getListenerPort(),
                requesterPort,
                list
        );
        MessageUtil.sendMessage(response);
    }
}