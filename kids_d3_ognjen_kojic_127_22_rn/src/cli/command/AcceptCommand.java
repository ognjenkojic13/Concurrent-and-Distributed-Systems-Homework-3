package cli.command;

import app.AppConfig;
import app.FollowerState;
import servent.message.AcceptMessage;
import servent.message.util.MessageUtil;

public class AcceptCommand implements CLICommand {

    @Override
    public String commandName() {
        return "accept";
    }

    @Override
    public void execute(String args) {
        try {
            int targetPort = Integer.parseInt(args.trim());
            FollowerState.acceptRequest(targetPort);

            AcceptMessage msg = new AcceptMessage(
                    AppConfig.myServentInfo.getListenerPort(),
                    targetPort
            );
            MessageUtil.sendMessage(msg);
            AppConfig.timestampedStandardPrint("Accepted follow request from: " + targetPort);
        } catch (NumberFormatException e) {
            AppConfig.timestampedErrorPrint("Invalid port in accept command.");
        }
    }
}