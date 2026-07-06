package servent.message;

import servent.message.BasicMessage;
import servent.message.MessageType;

public class SuspicionCheckMessage extends BasicMessage {
    private final int suspectedPort;

    public SuspicionCheckMessage(int senderPort, int receiverPort, int suspectedPort) {
        super(MessageType.SUSPICION_CHECK, senderPort, receiverPort, Integer.toString(suspectedPort));
        this.suspectedPort = suspectedPort;
    }

    public int getSuspectedPort() {
        return suspectedPort;
    }
}