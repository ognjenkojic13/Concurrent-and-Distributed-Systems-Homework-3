package servent.message;

public class TellListMessage extends BasicMessage {

    private static final long serialVersionUID = 123456789L;

    public TellListMessage(int senderPort, int receiverPort) {
        super(MessageType.TELL_LIST, senderPort, receiverPort, "");
    }

    public TellListMessage(int senderPort, int receiverPort, String fileList) {
        super(MessageType.TELL_LIST, senderPort, receiverPort, fileList);
    }
}