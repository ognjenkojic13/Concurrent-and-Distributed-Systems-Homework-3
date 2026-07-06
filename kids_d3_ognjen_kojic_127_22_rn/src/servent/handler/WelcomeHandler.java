package servent.handler;

import app.AppConfig;
import app.BackupManager;
import app.BuddyManager;
import app.ServentInfo;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.UpdateMessage;
import servent.message.WelcomeMessage;
import servent.message.util.MessageUtil;

import java.util.ArrayList;
import java.util.List;

public class WelcomeHandler implements MessageHandler {

	private final Message clientMessage;

	public WelcomeHandler(Message clientMessage) {
		this.clientMessage = clientMessage;
	}

	@Override
	public void run() {
		if (clientMessage.getMessageType() != MessageType.WELCOME) {
			AppConfig.timestampedErrorPrint("WelcomeHandler got wrong type.");
			return;
		}

		WelcomeMessage welcomeMsg = (WelcomeMessage) clientMessage;

		try {
			AppConfig.timestampedStandardPrint("Processing WELCOME from port " + welcomeMsg.getSenderPort());
			AppConfig.timestampedStandardPrint("Received DHT values: " + welcomeMsg.getValues());

			AppConfig.chordState.init(welcomeMsg);

			List<ServentInfo> known = new ArrayList<>();
			known.add(AppConfig.myServentInfo);

			if (AppConfig.chordState.getPredecessor() != null) {
				known.add(AppConfig.chordState.getPredecessor());
			}

			for (ServentInfo s : AppConfig.chordState.getSuccessorTable()) {
				if (s != null && !known.contains(s)) {
					known.add(s);
				}
			}

			AppConfig.chordState.addNodes(known);

			StringBuilder sb = new StringBuilder();
			for (ServentInfo si : known) {
				sb.append(si.getListenerPort()).append(",");
			}
			if (!known.isEmpty()) sb.setLength(sb.length() - 1);

			int nextPort = AppConfig.chordState.getNextNodePort();
			AppConfig.timestampedStandardPrint("Sending UPDATE to " + nextPort + " with ports: " + sb);

			UpdateMessage um = new UpdateMessage(
					AppConfig.myServentInfo.getListenerPort(),
					nextPort,
					sb.toString()
			);
			MessageUtil.sendMessage(um);

			BuddyManager.backupFrom(welcomeMsg.getSenderPort(), welcomeMsg.getValues());

			BackupManager.sendFileBackup(welcomeMsg.getSenderPort());
			BackupManager.sendDHTBackup(welcomeMsg.getSenderPort());

		} finally {
		}
	}
}