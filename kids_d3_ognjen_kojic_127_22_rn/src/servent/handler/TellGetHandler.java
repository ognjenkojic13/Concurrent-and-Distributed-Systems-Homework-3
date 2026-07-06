package servent.handler;

import app.AppConfig;
import app.ImageRepository;
import servent.message.Message;
import servent.message.TellGetMessage;

public class TellGetHandler implements MessageHandler {

	private final TellGetMessage tellMsg;

	public TellGetHandler(Message clientMessage) {
		this.tellMsg = (TellGetMessage) clientMessage;
	}

	@Override
	public void run() {
		String[] parts = tellMsg.getMessageText().split(":");
		if (parts.length != 2) {
			AppConfig.timestampedErrorPrint("TELL_GET message bad format: " + tellMsg.getMessageText());
			return;
		}

		int key = Integer.parseInt(parts[0]);
		String filename = parts[1];

		byte[] data = tellMsg.getFileData();

		ImageRepository.putFile(key, data, filename);
		AppConfig.timestampedStandardPrint("File downloaded and stored locally: " + filename);
	}
}