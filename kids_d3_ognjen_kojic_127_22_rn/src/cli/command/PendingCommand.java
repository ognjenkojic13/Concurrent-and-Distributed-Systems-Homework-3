package cli.command;

import app.FollowerState;

import java.util.Set;
import java.util.stream.Collectors;

public class PendingCommand implements CLICommand {

    @Override
    public String commandName() {
        return "pending";
    }

    @Override
    public void execute(String args) {
        Set<Integer> pending = FollowerState.getPendingRequests();
        if (pending.isEmpty()) {
            System.out.println("No pending follow requests.");
            return;
        }

        System.out.println("Pending follow requests:");
        String list = pending.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
        System.out.println(list);
    }
}