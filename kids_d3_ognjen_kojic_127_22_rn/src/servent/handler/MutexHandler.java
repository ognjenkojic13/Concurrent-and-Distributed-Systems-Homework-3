package servent.handler;

import app.AppConfig;
import mutex.SuzukiKasamiMutex;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.TokenRequestMessage;

public class MutexHandler implements MessageHandler {
    private final Message clientMessage;

    public MutexHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.TOKEN_REQUEST) {
            TokenRequestMessage trm = (TokenRequestMessage) clientMessage;
            SuzukiKasamiMutex.getInstance().receiveRequest(trm.getSenderId(), trm.getRequestNumber());
        }
    }
}