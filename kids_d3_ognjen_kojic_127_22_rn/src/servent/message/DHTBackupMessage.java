package servent.message;
import servent.message.BasicMessage;
import servent.message.MessageType;

public class DHTBackupMessage extends BasicMessage {
    public DHTBackupMessage(int senderPort, int receiverPort, String content) {
        super(MessageType.DHT_BACKUP, senderPort, receiverPort, content);
    }
}