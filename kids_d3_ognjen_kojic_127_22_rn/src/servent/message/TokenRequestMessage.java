package servent.message;

public class TokenRequestMessage extends BasicMessage {

    private final int senderId;
    private final int requestNumber;

    public TokenRequestMessage(int senderPort, int receiverPort, int senderId, int requestNumber) {
        super(MessageType.TOKEN_REQUEST, senderPort, receiverPort, "");
        this.senderId = senderId;
        this.requestNumber = requestNumber;
    }

    public int getSenderId() {
        return senderId;
    }

    public int getRequestNumber() {
        return requestNumber;
    }
}