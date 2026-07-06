package servent.handler;

import app.AppConfig;
import app.BackupManager;
import servent.message.Message;
import servent.message.MessageType;

public class FileBackupHandler implements MessageHandler {
    private final Message clientMessage;
    public FileBackupHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }
    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.FILE_BACKUP) return;
        BackupManager.applyFileBackup(clientMessage.getMessageText());
        AppConfig.timestampedStandardPrint("File backup received from: " + clientMessage.getSenderPort());
    }
}
