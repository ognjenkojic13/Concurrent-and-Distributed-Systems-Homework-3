package servent.message;

public class AskGetMessage extends BasicMessage {

	private static final long serialVersionUID = 234234234L;

	public AskGetMessage(int senderPort, int receiverPort, int key, String fileName) {
		super(MessageType.ASK_GET, senderPort, receiverPort, key + ":" + fileName);
	}
}