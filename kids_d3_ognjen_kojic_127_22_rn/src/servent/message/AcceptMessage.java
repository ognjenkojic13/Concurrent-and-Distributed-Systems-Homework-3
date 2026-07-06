package servent.message;

public class AcceptMessage extends BasicMessage {
    private static final long serialVersionUID = 753159753L;

    public AcceptMessage(int senderPort, int receiverPort) {
        super(MessageType.ACCEPT, senderPort, receiverPort);
    }
}