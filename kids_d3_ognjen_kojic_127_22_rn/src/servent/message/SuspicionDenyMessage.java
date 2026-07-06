package servent.message;

import servent.message.BasicMessage;
import servent.message.MessageType;

public class SuspicionDenyMessage extends BasicMessage {
    private final int suspectedPort;

    public SuspicionDenyMessage(int senderPort, int receiverPort, int suspectedPort) {
        super(MessageType.SUSPICION_DENY, senderPort, receiverPort, Integer.toString(suspectedPort));
        this.suspectedPort = suspectedPort;
    }

    public int getSuspectedPort() {
        return suspectedPort;
    }
}