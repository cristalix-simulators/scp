package dev.matswuuu.scp.reward;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.player.LobbyPlayerService;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.cristalix.core.data.IPlayerDataService;
import ru.cristalix.core.data.event.PlayerDataLoadEvent;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
public class WinRewardService {

    private final ConcurrentMap<UUID, int[]> pending = new ConcurrentHashMap<>();
    private final ConfigSupplier<WinRewardConfig> rewardConfig;
    private final LobbyPlayerService playerService;

    public WinRewardService(ConfigSupplier<WinRewardConfig> rewardConfig,
                            LobbyPlayerService playerService,
                            IPlayerDataService playerDataService) {
        this.rewardConfig = rewardConfig;
        this.playerService = playerService;
        playerDataService.subscribeToLoad(this::onPlayerDataLoad);
    }

    public void grant(UUID playerId) {
        var config = rewardConfig.get();

        SCPGamePlayer gamePlayer = getOnlineGamePlayer(playerId);
        if (gamePlayer != null) {
            apply(gamePlayer, config.getXp(), config.getCoins());
            return;
        }

        pending.merge(playerId, new int[]{config.getXp(), config.getCoins()},
                (current, reward) -> new int[]{current[0] + reward[0], current[1] + reward[1]});
    }

    private void onPlayerDataLoad(PlayerDataLoadEvent event) {
        var reward = pending.remove(event.getPlayer().getUniqueId());
        if (reward == null) return;

        SCPGamePlayer gamePlayer = event.getPlayer().getBungeePlayer();
        if (gamePlayer == null) return;
        apply(gamePlayer, reward[0], reward[1]);
    }

    private SCPGamePlayer getOnlineGamePlayer(UUID playerId) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline()) return null;
        return player.getBungeePlayer();
    }

    private void apply(SCPGamePlayer gamePlayer, int xp, int coins) {
        playerService.addXp(gamePlayer, xp);
        playerService.addCoins(gamePlayer, coins);
        log.info("Granted win reward: {} XP, {} coins to {}", xp, coins, gamePlayer.getId());
    }

}
