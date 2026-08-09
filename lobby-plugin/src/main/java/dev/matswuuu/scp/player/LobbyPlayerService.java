package dev.matswuuu.scp.player;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.reward.WinRewardConfig;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.constant.C7xEmoji;
import gg.cristalix.wada.component.hud.data.LobbyHud;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.statistic.IPlayerStatisticService;
import ru.cristalix.core.statistic.PlayerStatisticService;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
public class LobbyPlayerService implements SessionPlayerService {

    private final IPlayerStatisticService statisticService;
    private final ConfigSupplier<WinRewardConfig> rewardConfig;

    public LobbyPlayerService(IPlayerStatisticService statisticService,
                              ConfigSupplier<WinRewardConfig> rewardConfig) {
        this.statisticService = statisticService;
        this.rewardConfig = rewardConfig;
    }

    public void incrementPlaytime() {
        long millis = TimeUnit.MINUTES.toMillis(1);
        for (Player player : Bukkit.getOnlinePlayers()) {
            SCPGamePlayer gamePlayer = player.getBungeePlayer();
            addStatistics(gamePlayer, StatisticsKey.LOBBY_PLAYTIME, millis);
        }
    }

    public void addStatistics(SCPGamePlayer gamePlayer, StatisticsKey key, long value) {
        if (value == 0) return;
        var topData = gamePlayer.getTopData();
        topData.merge(key, value, Long::sum);
        statisticService.addStatistic(gamePlayer.getId(), key.name(), value)
                .exceptionally(error -> {
                    log.error("Failed to add statistic '{}' for player '{}'", key, gamePlayer.getId(), error);
                    return null;
                });
    }

    @Override
    public SCPPlayer getSessionPlayer(UUID playerId) {
        Player player = Bukkit.getPlayer(playerId);
        return player == null ? null : player.getBungeePlayer();
    }

    @Override
    public void updateTagsFor(SCPPlayer viewer) {

    }

    @Override
    public void updateTagsOf(SCPPlayer target) {

    }

    @Override
    public void setNameTags(SCPPlayer scpPlayer, List<String> tags) {

    }

    private double getXpRequirement() {
        return Math.max(1, rewardConfig.get().getXpRequirement());
    }

    private int getLevel(int xp) {
        return (int) Math.floor(Math.sqrt(xp / getXpRequirement()));
    }

    private int getNextXp(int level) {
        return (int) (getXpRequirement() * Math.pow(level, 2));
    }

    public void updateHud(SCPGamePlayer gamePlayer) {
        Player player = gamePlayer.getPlayer();
        if (player == null || !player.isOnline()) return;

        var xp = gamePlayer.getXp();
        var level = Math.max(1, getLevel(xp));
        var previousLevelXp = getNextXp(level - 1);
        var nextLevelXp = getNextXp(level + 1);

        var lobbyHud = LobbyHud.builder()
                .money(gamePlayer.getCoins())
                .level(level + C7xEmoji.STAR)
                .currentExp(xp - previousLevelXp)
                .maxExp(nextLevelXp)
                .build();
        Wada.get().getHudManager().enableHudElement(lobbyHud, player);
    }
    
    public void addXp(SCPGamePlayer gamePlayer, int xp) {
        var newXp = gamePlayer.getXp() + xp;
        gamePlayer.setXp(newXp);
        updateHud(gamePlayer);
    }

    public void addCoins(SCPGamePlayer gamePlayer, int coins) {
        var newCoins = gamePlayer.getCoins() + coins;
        gamePlayer.setCoins(newCoins);
        updateHud(gamePlayer);
    }

}
