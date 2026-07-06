package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;

public class PutHandler implements MessageHandler {

	private Message clientMessage;

	public PutHandler(Message clientMessage) {
		this.clientMessage = clientMessage;
	}

	@Override
	public void run() {
		if (clientMessage.getMessageType() == MessageType.PUT) {
			String[] splitText = clientMessage.getMessageText().split(":");
			if (splitText.length >= 2) {
				try {
					int key = Integer.parseInt(splitText[0]);
					int value = Integer.parseInt(splitText[1]);

					boolean isPublic = true;

					if (splitText.length == 3) {
						isPublic = Boolean.parseBoolean(splitText[2]);
					}

					AppConfig.chordState.putValue(key, value, isPublic);
				} catch (NumberFormatException e) {
					AppConfig.timestampedErrorPrint("Got PUT message with bad format: " + clientMessage.getMessageText());
				}
			} else {
				AppConfig.timestampedErrorPrint("Invalid PUT message format: " + clientMessage.getMessageText());
			}
		} else {
			AppConfig.timestampedErrorPrint("PutHandler received non-PUT message.");
		}
	}
}