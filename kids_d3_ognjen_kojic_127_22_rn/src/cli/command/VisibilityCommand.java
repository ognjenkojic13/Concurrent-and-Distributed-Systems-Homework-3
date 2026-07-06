package cli.command;

import app.AppConfig;
import app.FollowerState;

public class VisibilityCommand implements CLICommand {

    @Override
    public String commandName() {
        return "visibility";
    }

    @Override
    public void execute(String args) {
        if (args == null) {
            AppConfig.timestampedErrorPrint("Usage: visibility [public|private]");
            return;
        }

        String mode = args.trim().toLowerCase();
        switch (mode) {
            case "public" -> {
                FollowerState.setVisibility(true);
                AppConfig.timestampedStandardPrint("Visibility set to PUBLIC.");
            }
            case "private" -> {
                FollowerState.setVisibility(false);
                AppConfig.timestampedStandardPrint("Visibility set to PRIVATE.");
            }
            default -> AppConfig.timestampedErrorPrint("Invalid visibility mode. Use public or private.");
        }
    }
}