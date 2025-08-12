package dev.matswuuu.scp.lobby.player;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.player.data.TopDataKey;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.player.StateMap;
import dev.matswuuu.scp.plugin.role.configuration.Role;
import dev.matswuuu.sprukkit.statistic.StatisticService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LobbySessionPlayerService implements SessionPlayerService {

    StatisticService statisticService;

    public void addStatistics(SCPGamePlayer gamePlayer, TopDataKey key, long value) {
        var topData = gamePlayer.getTopData();
        topData.merge(key, value, Long::sum);
        statisticService.addStatistic(gamePlayer.getId(), key.name(), value);
    }

    @Override
    public SCPPlayer getSessionPlayer(UUID playerId) {
        if (Bukkit.getPlayer(playerId) == null) return null;

        return new SCPPlayer() {
            @Override
            public UUID getId() {
                return playerId;
            }

            @Override
            public Player getPlayer() {
                return Bukkit.getPlayer(playerId);
            }

            @Override
            public StateMap getStateMap() {
                return new StateMap();
            }

            @Override
            public Role getRole() {
                return Role.NULL;
            }

            @Override
            public double getHealth() {
                return 0;
            }

            @Override
            public void setHealth(double health) {

            }

            @Override
            public int getStamina() {
                return 0;
            }

            @Override
            public void setStamina(int stamina) {

            }

            @Override
            public String getUniqueId() {
                return "";
            }

            @Override
            public Map<String, Long> getCooldownMap() {
                return Map.of();
            }
        };
    }

}
