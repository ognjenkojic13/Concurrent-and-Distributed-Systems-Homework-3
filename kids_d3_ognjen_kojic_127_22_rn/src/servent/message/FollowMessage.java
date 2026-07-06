package servent.message;

public class FollowMessage extends BasicMessage {
    private static final long serialVersionUID = 3471298471984L;

    public FollowMessage(int senderPort, int receiverPort) {
        super(MessageType.FOLLOW, senderPort, receiverPort);
    }
}
