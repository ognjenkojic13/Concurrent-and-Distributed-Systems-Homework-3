package cli.command;

import app.AppConfig;
import app.ServentInfo;
import servent.message.LeaveMessage;
import servent.message.util.MessageUtil;
import cli.CLIParser;
import servent.SimpleServentListener;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class StopCommand implements CLICommand {

	private CLIParser parser;
	private SimpleServentListener listener;

	public StopCommand(CLIParser parser, SimpleServentListener listener) {
		this.parser = parser;
		this.listener = listener;
	}

	@Override
	public String commandName() {
		return "stop";
	}

	private boolean isNodeAlive(String ip, int port) {
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress(ip, port), 500);
			return true;
		} catch (IOException e) {
			return false;
		}
	}

	@Override
	public void execute(String args) {
		AppConfig.timestampedStandardPrint("Sending LEAVE...");

		ServentInfo pred = AppConfig.chordState.getPredecessor();
		ServentInfo[] succTable = AppConfig.chordState.getSuccessorTable();
		ServentInfo succ = (succTable.length > 0) ? succTable[0] : null;

		if (pred != null && isNodeAlive(pred.getIpAddress(), pred.getListenerPort())) {
			LeaveMessage lm = new LeaveMessage(AppConfig.myServentInfo.getListenerPort(), pred.getListenerPort());
			MessageUtil.sendMessage(lm);
		}

		if (succ != null && isNodeAlive(succ.getIpAddress(), succ.getListenerPort())) {
			LeaveMessage lm = new LeaveMessage(AppConfig.myServentInfo.getListenerPort(), succ.getListenerPort());
			MessageUtil.sendMessage(lm);
		}

		AppConfig.timestampedStandardPrint("Stopping...");
		parser.stop();
		listener.stop();
	}
}
