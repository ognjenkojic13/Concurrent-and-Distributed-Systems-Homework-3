package servent.message;

public class TellGetMessage extends BasicMessage {

	private static final long serialVersionUID = 10101010L;

	private final byte[] fileData;

	public TellGetMessage(int senderPort, int receiverPort, String metadata, byte[] fileData) {
		super(MessageType.TELL_GET, senderPort, receiverPort, metadata);
		this.fileData = fileData;
	}

	public byte[] getFileData() {
		return fileData;
	}
}