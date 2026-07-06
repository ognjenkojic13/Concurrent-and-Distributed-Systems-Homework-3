package servent;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.AppConfig;
import app.Cancellable;
import servent.handler.*;
import servent.message.Message;
import servent.message.util.MessageUtil;

public class SimpleServentListener implements Runnable, Cancellable {

	private volatile boolean working = true;

	public SimpleServentListener() {

	}

	/*
	 * Thread pool for executing the handlers. Each client will get it's own handler thread.
	 */
	private final ExecutorService threadPool = Executors.newWorkStealingPool();

	@Override
	public void run() {
		ServerSocket listenerSocket = null;
		try {
			listenerSocket = new ServerSocket(AppConfig.myServentInfo.getListenerPort(), 100);
			/*
			 * If there is no connection after 1s, wake up and see if we should terminate.
			 */
			listenerSocket.setSoTimeout(1000);
		} catch (IOException e) {
			AppConfig.timestampedErrorPrint("Couldn't open listener socket on: " + AppConfig.myServentInfo.getListenerPort());
			System.exit(0);
		}


		while (working) {
			try {
				Message clientMessage;

				Socket clientSocket = listenerSocket.accept();

				clientMessage = MessageUtil.readMessage(clientSocket);

				if (clientMessage == null) {
					continue;
				}

				AppConfig.timestampedStandardPrint("RECEIVED: " + clientMessage.getMessageType()
						+ " from " + clientMessage.getSenderPort()
						+ " → " + clientMessage.getReceiverPort()
						+ " | Content: " + clientMessage.getMessageText());
				MessageHandler messageHandler = new NullHandler(clientMessage);

				switch (clientMessage.getMessageType()) {
					case NEW_NODE:
						messageHandler = new NewNodeHandler(clientMessage);
						break;
					case WELCOME:
						messageHandler = new WelcomeHandler(clientMessage);
						break;
					case SORRY:
						messageHandler = new SorryHandler(clientMessage);
						break;
					case UPDATE:
						AppConfig.timestampedStandardPrint("SimpleServentListener: Dispatching UPDATE to handler.");
						messageHandler = new UpdateHandler(clientMessage);
						break;
					case PUT:
						messageHandler = new PutHandler(clientMessage);
						break;
					case ASK_GET:
						messageHandler = new AskGetHandler(clientMessage);
						break;
					case TELL_GET:
						messageHandler = new TellGetHandler(clientMessage);
						break;
					case POISON:
						break;

					case LEAVE:
						messageHandler = new LeaveHandler(clientMessage);
						break;
					case FOLLOW:
						messageHandler = new FollowHandler(clientMessage);
						break;
					case ACCEPT:
						messageHandler = new AcceptHandler(clientMessage);
						break;
					case IMAGE_REQUEST:
						messageHandler = new ImageRequestHandler(clientMessage);
						break;
					case IMAGE_RESPONSE:
						messageHandler = new ImageResponseHandler(clientMessage);
						break;
					case PING:
						messageHandler = new PingHandler(clientMessage);
						break;
					case PONG:
						messageHandler = new PongHandler(clientMessage);
						break;
					case RECOVERY:
						messageHandler = new RecoveryHandler(clientMessage);
						break;
					case DHT_BACKUP:
						messageHandler = new DHTBackupHandler(clientMessage);
						break;
					case TOKEN_REQUEST:
						messageHandler = new MutexHandler(clientMessage);
						break;

					case TOKEN:
						messageHandler = new TokenHandler(clientMessage);
						break;
					case FILE_BACKUP:
						messageHandler = new FileBackupHandler(clientMessage);
						break;
					case TELL_LIST:
						if (clientMessage.getMessageText().isBlank()) {
							Set<String> allFiles = app.ImageRepository.listFiles();
							Set<String> publicFiles = new HashSet<>();
							for (String f : allFiles) {
								int key = Math.abs(f.hashCode());
								if (app.ImageRepository.isPublic(key)) {
									publicFiles.add(f);
								}
							}
							String response = String.join("\n", publicFiles);
							MessageUtil.sendMessage(
									new servent.message.TellListMessage(
											clientMessage.getReceiverPort(),
											clientMessage.getSenderPort(),
											response
									)
							);
						} else {
							messageHandler = new TellListHandler(clientMessage);
						}
						break;
					case SUSPICION_CHECK:
						messageHandler = new SuspicionCheckHandler(clientMessage);
						break;
					case SUSPICION_CONFIRM:
						messageHandler = new SuspicionConfirmHandler(clientMessage);
						break;
					case SUSPICION_DENY:
						messageHandler = new SuspicionDenyHandler(clientMessage);
						break;


				}

				threadPool.submit(messageHandler);
			} catch (SocketTimeoutException timeoutEx) {
				//Uncomment the next line to see that we are waking up every second.
//				AppConfig.timedStandardPrint("Waiting...");
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	@Override
	public void stop() {
		this.working = false;
	}

}
