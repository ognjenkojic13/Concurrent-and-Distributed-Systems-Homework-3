package servent.message;

public class LeaveMessage extends BasicMessage {

    private static final long serialVersionUID = 8451237842315745L;

    public LeaveMessage(int senderPort, int receiverPort) {
        super(MessageType.LEAVE, senderPort, receiverPort);
    }
}