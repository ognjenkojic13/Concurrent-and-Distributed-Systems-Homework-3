package servent.handler;

import app.AppConfig;
import mutex.SuzukiKasamiMutex;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.TokenMessage;

public class TokenHandler implements MessageHandler {
    private final Message clientMessage;

    public TokenHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.TOKEN) {
            TokenMessage tm = (TokenMessage) clientMessage;
            SuzukiKasamiMutex.getInstance().receiveToken(tm.getToken());
        }
    }
}