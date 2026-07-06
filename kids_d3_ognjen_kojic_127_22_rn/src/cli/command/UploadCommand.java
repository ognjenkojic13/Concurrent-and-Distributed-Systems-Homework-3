package cli.command;

import app.ImageRepository;

public class UploadCommand implements CLICommand {

    @Override
    public String commandName() {
        return "upload";
    }

    @Override
    public void execute(String args) {
        if (args == null || args.isBlank()) {
            System.out.println("Usage: upload [file_name] [public|private]");
            return;
        }

        String[] parts = args.trim().split("\\s+");

        if (parts.length != 2) {
            System.out.println("Usage: upload [file_name] [public|private]");
            return;
        }

        String fileName = parts[0];
        String visibility = parts[1];

        boolean isPublic = visibility.equalsIgnoreCase("public");
        if (!isPublic && !visibility.equalsIgnoreCase("private")) {
            System.out.println("Visibility must be 'public' or 'private'");
            return;
        }

        ImageRepository.uploadFile(fileName.trim(), isPublic);
    }
}
