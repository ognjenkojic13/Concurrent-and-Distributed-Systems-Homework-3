package cli.command;

import app.AppConfig;
import servent.message.TellListMessage;
import servent.message.util.MessageUtil;

public class ListFilesCommand implements CLICommand {

    @Override
    public String commandName() {
        return "list_files";
    }

    @Override
    public void execute(String args) {
        int targetPort;
        try {
            targetPort = Integer.parseInt(args.trim());
        } catch (Exception e) {
            System.out.println("Usage: list_files [target_port]");
            return;
        }

        MessageUtil.sendMessage(new TellListMessage(AppConfig.myServentInfo.getListenerPort(), targetPort));
    }
}