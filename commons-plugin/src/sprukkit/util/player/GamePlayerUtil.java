package dev.matswuuu.sprukkit.util.player;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@UtilityClass
public class GamePlayerUtil {

    @SuppressWarnings("unchecked")
    public <T extends GamePlayer> T findGamePlayer(Player player, Class<T> targetClass) {
        if (player == null) return null;
        var gamePlayer = player.getBungeePlayer();
        return targetClass.isAssignableFrom(gamePlayer.getClass()) ? (T) gamePlayer : null;
    }

    public <T extends GamePlayer> T getGamePlayer(Player player) {
        return player == null ? null : player.getBungeePlayer();
    }

    public <T extends GamePlayer> T getGamePlayer(UUID playerId) {
        return getGamePlayer(Bukkit.getPlayer(playerId));
    }

}
