package dev.matswuuu.scp.leaderboard.command;

import dev.matswuuu.scp.leaderboard.LeaderboardService;
import ru.cristalix.core.commander.BukkitCommand;

public class LeaderboardCommand extends BukkitCommand {

    public LeaderboardCommand(LeaderboardService leaderboardService) {
        super("board");
        addSubCommand(new UpdateLeaderboardCommand(leaderboardService));
    }

}
