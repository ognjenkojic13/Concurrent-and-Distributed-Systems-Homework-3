// servent.message.RecoveryMessage.java
package servent.message;

import java.util.Map;

public class RecoveryMessage extends BasicMessage {

    private static final long serialVersionUID = 812345678901L;

    private final Map<Integer, Integer> recoveredValues;

    public RecoveryMessage(int senderPort, int receiverPort, Map<Integer, Integer> recoveredValues) {
        super(MessageType.RECOVERY, senderPort, receiverPort, "");
        this.recoveredValues = recoveredValues;
    }

    public Map<Integer, Integer> getRecoveredValues() {
        return recoveredValues;
    }
}