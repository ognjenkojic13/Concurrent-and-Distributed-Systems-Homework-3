package cli.command;

import app.ImageRepository;

public class RemoveFileCommand implements CLICommand {

    @Override
    public String commandName() {
        return "remove_file";
    }

    @Override
    public void execute(String args) {
        if (args == null || args.isBlank()) {
            System.out.println("Usage: remove_file [file_name]");
            return;
        }

        String fileName = args.trim();
        boolean removed = ImageRepository.removeFile(fileName);

        if (removed) {
            System.out.println("File '" + fileName + "' successfully removed.");
        } else {
            System.out.println("Failed to remove file: " + fileName);
        }
    }
}