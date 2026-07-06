package servent.handler;

import app.AppConfig;
import app.BackupManager;
import app.BuddyManager;
import app.ServentInfo;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.UpdateMessage;
import servent.message.util.MessageUtil;

import java.util.*;
import java.util.stream.Collectors;

public class UpdateHandler implements MessageHandler {

	private final Message clientMessage;

	public UpdateHandler(Message clientMessage) {
		this.clientMessage = clientMessage;
	}

	@Override
	public void run() {
		if (clientMessage.getMessageType() != MessageType.UPDATE) {
			AppConfig.timestampedErrorPrint("UpdateHandler got wrong message type.");
			return;
		}

		try {
			AppConfig.timestampedStandardPrint("UpdateHandler: received UPDATE from " + clientMessage.getSenderPort() +
					" with content: " + clientMessage.getMessageText());

			String[] ports = clientMessage.getMessageText().split(",");
			Set<Integer> seenPorts = Arrays.stream(ports)
					.map(Integer::parseInt)
					.collect(Collectors.toSet());

			List<ServentInfo> newNodeList = seenPorts.stream()
					.map(p -> new ServentInfo("localhost", p))
					.collect(Collectors.toList());

			AppConfig.chordState.addNodes(newNodeList);

			BuddyManager.backupFrom(clientMessage.getSenderPort(), AppConfig.chordState.getValueMap());

			BackupManager.sendFileBackup(clientMessage.getSenderPort());
			BackupManager.sendDHTBackup(clientMessage.getSenderPort());

			if (seenPorts.contains(AppConfig.myServentInfo.getListenerPort())) {
				AppConfig.timestampedStandardPrint("Already seen. Stopping propagation.");
				return;
			}

			seenPorts.add(AppConfig.myServentInfo.getListenerPort());

			String updatedPorts = seenPorts.stream()
					.map(Object::toString)
					.collect(Collectors.joining(","));

			int nextPort = AppConfig.chordState.getNextNodePort();
			AppConfig.timestampedStandardPrint("Propagating UPDATE to " + nextPort);

			UpdateMessage nextUpdate = new UpdateMessage(
					AppConfig.myServentInfo.getListenerPort(),
					nextPort,
					updatedPorts
			);
			MessageUtil.sendMessage(nextUpdate);

		} finally {
		}
	}
}