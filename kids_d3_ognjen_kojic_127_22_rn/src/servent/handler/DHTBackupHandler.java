package servent.handler;

import app.AppConfig;
import app.BackupManager;
import servent.message.Message;
import servent.message.MessageType;

public class DHTBackupHandler implements MessageHandler {
    private final Message clientMessage;
    public DHTBackupHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }
    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.DHT_BACKUP) return;
        var parsed = BackupManager.parseDHT(clientMessage.getMessageText());
        AppConfig.chordState.getValueMap().putAll(parsed);
        AppConfig.timestampedStandardPrint("DHT backup received from: " + clientMessage.getSenderPort());
    }
}