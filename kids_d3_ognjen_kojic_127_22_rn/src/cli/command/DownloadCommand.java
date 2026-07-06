package cli.command;

import app.AppConfig;
import servent.message.AskGetMessage;
import servent.message.util.MessageUtil;

public class DownloadCommand implements CLICommand {

    @Override
    public String commandName() {
        return "download";
    }

    @Override
    public void execute(String args) {
        if (args == null || args.isBlank()) {
            System.out.println("Usage: download [file_name]");
            return;
        }

        String fileName = args.trim();
        int key = Math.abs(fileName.hashCode());
        int targetPort = AppConfig.chordState.getValue(key);

        if (targetPort == -1) {
            System.out.println("File not found in DHT.");
            return;
        }

        MessageUtil.sendMessage(new AskGetMessage(
                AppConfig.myServentInfo.getListenerPort(),
                targetPort,
                key,
                fileName
        ));
    }
}