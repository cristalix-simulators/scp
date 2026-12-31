package dev.matswuuu.scp.leaderboard.listener;

import dev.matswuuu.scp.leaderboard.LeaderboardService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinLeaderboardEventListener implements Listener {

    private final LeaderboardService leaderboardService;

    public PlayerJoinLeaderboardEventListener(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        leaderboardService.updateSelfLeaderboards(player);
    }

}
