package servent.message;

import mutex.Token;

public class TokenMessage extends BasicMessage {
    private final Token token;

    public TokenMessage(int senderPort, int receiverPort, Token token) {
        super(MessageType.TOKEN, senderPort, receiverPort, "");
        this.token = token;
    }

    public Token getToken() {
        return token;
    }
}