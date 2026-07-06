package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.RecoveryMessage;

public class RecoveryHandler implements MessageHandler {

    private final Message clientMessage;

    public RecoveryHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.RECOVERY) {
            AppConfig.timestampedErrorPrint("RecoveryHandler got wrong message type.");
            return;
        }

        RecoveryMessage rm = (RecoveryMessage) clientMessage;
        AppConfig.chordState.getValueMap().putAll(rm.getRecoveredValues());
        AppConfig.timestampedStandardPrint("Data restored from backup. Values: " + rm.getRecoveredValues());
    }
}