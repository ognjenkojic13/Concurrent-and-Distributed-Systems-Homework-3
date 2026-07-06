package servent.message;

import servent.message.BasicMessage;
import servent.message.MessageType;

public class SuspicionConfirmMessage extends BasicMessage {
    private final int suspectedPort;

    public SuspicionConfirmMessage(int senderPort, int receiverPort, int suspectedPort) {
        super(MessageType.SUSPICION_CONFIRM, senderPort, receiverPort, Integer.toString(suspectedPort));
        this.suspectedPort = suspectedPort;
    }

    public int getSuspectedPort() {
        return suspectedPort;
    }
}