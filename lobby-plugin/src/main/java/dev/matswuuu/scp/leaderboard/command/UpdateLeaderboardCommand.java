package dev.matswuuu.scp.leaderboard.command;

import dev.matswuuu.scp.leaderboard.LeaderboardService;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class UpdateLeaderboardCommand extends BukkitCommand {

    private final LeaderboardService leaderboardService;

    public UpdateLeaderboardCommand(LeaderboardService leaderboardService) {
        super("update");
        this.leaderboardService = leaderboardService;
        setPermission("leaderboard.update");
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        leaderboardService.updateLeaderboards(true);
        execution.getSender().sendMessage("Updated leaderboards");
    }

}
