package servent.message;

public class ImageRequestMessage extends BasicMessage {
    private static final long serialVersionUID = 519283741253L;

    public ImageRequestMessage(int senderPort, int receiverPort) {
        super(MessageType.IMAGE_REQUEST, senderPort, receiverPort);
    }
}