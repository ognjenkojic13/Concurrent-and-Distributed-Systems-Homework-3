package servent.handler;

import app.AppConfig;
import app.ServentInfo;
import servent.message.Message;
import servent.message.MessageType;

public class LeaveHandler implements MessageHandler {

    private final Message clientMessage;

    public LeaveHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() != MessageType.LEAVE) {
            AppConfig.timestampedErrorPrint("LeaveHandler got wrong type.");
            return;
        }

        int leavingPort = clientMessage.getSenderPort();
        AppConfig.timestampedStandardPrint("Node at port " + leavingPort + " is leaving the network.");

        try {
            ServentInfo[] succTable = AppConfig.chordState.getSuccessorTable();
            for (int i = 0; i < succTable.length; i++) {
                if (succTable[i] != null && succTable[i].getListenerPort() == leavingPort) {
                    succTable[i] = null;
                }
            }

            ServentInfo pred = AppConfig.chordState.getPredecessor();
            if (pred != null && pred.getListenerPort() == leavingPort) {
                AppConfig.chordState.setPredecessor(null);
            }

            AppConfig.chordState.removeNeighbor(leavingPort);
            AppConfig.timestampedStandardPrint("Updated state after removal of port " + leavingPort);
        } finally {
        }
    }
}