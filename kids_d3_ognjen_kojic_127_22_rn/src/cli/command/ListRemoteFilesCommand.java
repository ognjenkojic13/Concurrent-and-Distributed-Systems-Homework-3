package cli.command;

import app.AppConfig;
import servent.message.ImageRequestMessage;
import servent.message.util.MessageUtil;

public class ListRemoteFilesCommand implements CLICommand {

    @Override
    public String commandName() {
        return "list_files";
    }

    @Override
    public void execute(String args) {
        try {
            int targetPort = Integer.parseInt(args.trim());
            ImageRequestMessage msg = new ImageRequestMessage(
                    AppConfig.myServentInfo.getListenerPort(), targetPort
            );
            MessageUtil.sendMessage(msg);
        } catch (Exception e) {
            AppConfig.timestampedErrorPrint("Usage: list_files [port]");
        }
    }
}