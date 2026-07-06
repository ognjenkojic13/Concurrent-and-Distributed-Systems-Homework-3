package servent.message;

public class ImageResponseMessage extends BasicMessage {
    private static final long serialVersionUID = 12934891823L;

    public ImageResponseMessage(int senderPort, int receiverPort, String fileList) {
        super(MessageType.IMAGE_RESPONSE, senderPort, receiverPort, fileList);
    }
}
