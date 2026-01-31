package dev.matswuuu.scp.lobby.player;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.player.StatisticsKey;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.common.constant.C7xEmoji;
import gg.cristalix.wada.component.hud.data.LobbyHud;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.openstat.IOpenStatService;

import java.util.List;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LobbyPlayerService implements SessionPlayerService {

    private static final double MULTIPLIER = 100;

    PlayerStatisticService statisticService;
    Wada wada;

    public void addStatistics(SCPGamePlayer gamePlayer, StatisticsKey key, long value) {
        if (value == 0) return;
        var topData = gamePlayer.getTopData();
        topData.merge(key, value, Long::sum);
        statisticService.addStatistics(gamePlayer.getId(), key, value);
    }

    @Override
    public SCPPlayer getSessionPlayer(UUID playerId) {
        return GamePlayerUtil.getGamePlayer(playerId);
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

    private int getLevel(int xp) {
        return (int) Math.floor(Math.sqrt(xp / MULTIPLIER));
    }

    private int getNextXp(int level) {
        return (int) (MULTIPLIER * Math.pow(level, 2));
    }

    public void updateHud(SCPGamePlayer gamePlayer) {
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
        wada.getHudManager().enableHudElement(lobbyHud, gamePlayer.getPlayer());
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
