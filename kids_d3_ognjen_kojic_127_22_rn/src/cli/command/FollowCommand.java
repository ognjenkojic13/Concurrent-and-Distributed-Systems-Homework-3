package cli.command;

import app.AppConfig;
import app.FollowerState;
import servent.message.FollowMessage;
import servent.message.util.MessageUtil;

public class FollowCommand implements CLICommand {

    @Override
    public String commandName() {
        return "follow";
    }

    @Override
    public void execute(String args) {
        try {
            int targetPort = Integer.parseInt(args.trim());

            FollowerState.requestFollow(targetPort);
            FollowMessage msg = new FollowMessage(
                    AppConfig.myServentInfo.getListenerPort(),
                    targetPort
            );
            MessageUtil.sendMessage(msg);
            AppConfig.timestampedStandardPrint("Sent follow request to: " + targetPort);
        } catch (NumberFormatException e) {
            AppConfig.timestampedErrorPrint("Invalid port in follow command.");
        }
    }
}