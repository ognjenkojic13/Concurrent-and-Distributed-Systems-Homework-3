package servent.message;

import servent.message.BasicMessage;
import servent.message.MessageType;

public class FileBackupMessage extends BasicMessage {
    public FileBackupMessage(int senderPort, int receiverPort, String content) {
        super(MessageType.FILE_BACKUP, senderPort, receiverPort, content);
    }
}