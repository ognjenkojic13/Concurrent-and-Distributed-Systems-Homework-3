package servent.handler;

import app.AppConfig;
import app.ImageRepository;
import servent.message.BasicMessage;
import servent.message.Message;
import servent.message.TellGetMessage;
import servent.message.util.MessageUtil;

public class AskGetHandler implements MessageHandler {

	private final Message clientMessage;

	public AskGetHandler(Message clientMessage) {
		this.clientMessage = clientMessage;
	}

	@Override
	public void run() {
		String[] parts = clientMessage.getMessageText().split(":");
		if (parts.length != 2) {
			AppConfig.timestampedErrorPrint("ASK_GET message bad format: " + clientMessage.getMessageText());
			return;
		}

		int key = Integer.parseInt(parts[0]);
		String filename = parts[1];

		byte[] data = ImageRepository.getFile(key);
		if (data == null) {
			AppConfig.timestampedErrorPrint("ASK_GET: No data found for key " + key);
			return;
		}

		Message response = new TellGetMessage(
				AppConfig.myServentInfo.getListenerPort(),
				clientMessage.getSenderPort(),
				key + ":" + filename,
				data
		);
		MessageUtil.sendMessage(response);
	}
}