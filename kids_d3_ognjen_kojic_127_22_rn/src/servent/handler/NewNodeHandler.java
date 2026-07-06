package servent.handler;

import app.AppConfig;
import app.ServentInfo;
import servent.message.*;
import servent.message.util.MessageUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class NewNodeHandler implements MessageHandler {

	private final Message clientMessage;

	public NewNodeHandler(Message clientMessage) {
		this.clientMessage = clientMessage;
	}

	@Override
	public void run() {
		if (clientMessage.getMessageType() != MessageType.NEW_NODE) {
			AppConfig.timestampedErrorPrint("NEW_NODE handler got wrong type.");
			return;
		}

		int newNodePort = clientMessage.getSenderPort();
		ServentInfo newNodeInfo = new ServentInfo("localhost", newNodePort);

		try {
			if (AppConfig.chordState.isCollision(newNodeInfo.getChordId())) {
				AppConfig.timestampedErrorPrint("Collision detected. Sending SORRY to " + newNodePort);
				Message sry = new SorryMessage(AppConfig.myServentInfo.getListenerPort(), newNodePort);
				MessageUtil.sendMessage(sry);
				return;
			}

			boolean isMyPred = AppConfig.chordState.getAllNodeInfo().isEmpty()
					|| AppConfig.chordState.isKeyMine(newNodeInfo.getChordId());

			if (isMyPred) {
				AppConfig.timestampedStandardPrint("Node " + newNodePort + " is my new predecessor.");

				ServentInfo hisPred = AppConfig.chordState.getPredecessor();
				if (hisPred == null) hisPred = AppConfig.myServentInfo;

				AppConfig.chordState.setPredecessor(newNodeInfo);

				Map<Integer, Integer> myValues = AppConfig.chordState.getValueMap();
				Map<Integer, Integer> hisValues = new HashMap<>();

				int myId = AppConfig.myServentInfo.getChordId();
				int hisPredId = hisPred.getChordId();
				int newNodeId = newNodeInfo.getChordId();

				for (Entry<Integer, Integer> entry : myValues.entrySet()) {
					int key = entry.getKey();
					int val = entry.getValue();

					if (hisPredId == myId) {
						if (myId < newNodeId) {
							if (key > myId && key <= newNodeId) hisValues.put(key, val);
						} else {
							if (key > myId || key <= newNodeId) hisValues.put(key, val);
						}
					} else if (hisPredId < myId) {
						if (key <= newNodeId) hisValues.put(key, val);
					} else {
						if (hisPredId > newNodeId) {
							if (key > hisPredId || key <= newNodeId) hisValues.put(key, val);
						} else {
							if (key > hisPredId && key <= newNodeId) hisValues.put(key, val);
						}
					}
				}

				for (Integer k : hisValues.keySet()) {
					myValues.remove(k);
				}

				AppConfig.chordState.setValueMap(myValues);

				AppConfig.timestampedStandardPrint("Sending WELCOME to " + newNodePort + " with keys: " + hisValues.keySet());
				Message welcomeMsg = new WelcomeMessage(AppConfig.myServentInfo.getListenerPort(), newNodePort, hisValues);
				MessageUtil.sendMessage(welcomeMsg);

			} else {
				ServentInfo nextNode = AppConfig.chordState.getNextNodeForKey(newNodeInfo.getChordId());
				AppConfig.timestampedStandardPrint("Forwarding NEW_NODE from " + newNodePort + " to " + nextNode.getListenerPort());
				Message forward = new NewNodeMessage(newNodePort, nextNode.getListenerPort());
				MessageUtil.sendMessage(forward);
			}
		} finally {
		}
	}
}