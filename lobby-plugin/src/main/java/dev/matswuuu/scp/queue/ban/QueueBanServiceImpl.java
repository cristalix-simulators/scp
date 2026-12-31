package dev.matswuuu.scp.queue.ban;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.TimeFormatter;
import ru.cristalix.core.i18n.I18n;
import lombok.Setter;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class QueueBanServiceImpl implements QueueBanService {

    @Setter
    @NonFinal
    boolean enabled;

    private SCPGamePlayer getSessionPlayer(UUID playerId) {
        return Bukkit.getPlayer(playerId).getBungeePlayer();
    }

    private long getUnbanTime(UUID playerId) {
        if (!enabled) return -1;

        var gamePlayer = getSessionPlayer(playerId);
        var unbanTime = gamePlayer.getUnbanTime();
        if (unbanTime != -1 && System.currentTimeMillis() > unbanTime) {
            unbanTime = -1;
            gamePlayer.setUnbanTime(unbanTime);
        }

        return unbanTime;
    }

    @Override
    public boolean isBanned(UUID playerId) {
        if (!enabled) return false;
        return getUnbanTime(playerId) > System.currentTimeMillis();
    }

    @Override
    public void ban(UUID playerId, long duration, TimeUnit timeUnit) {
        if (!enabled) return;
        var gamePlayer = getSessionPlayer(playerId);
        gamePlayer.setUnbanTime(System.currentTimeMillis() + timeUnit.toMillis(duration));
    }

    @Override
    public String getUnbanMessage(UUID playerId) {
        if (!enabled) return "";

        var unbanTime = getUnbanTime(playerId);
        if (unbanTime == -1) return "";

        var unbanDate = TimeFormatter.ofMilliseconds(unbanTime)
                .with(TimeFormatter.TimeField.values())
                .get();
        var duration = TimeFormatter.ofMilliseconds(unbanTime - System.currentTimeMillis())
                .with(TimeFormatter.TimeField.values())
                .get();

        return I18n.of("", unbanDate, duration);
    }

    @Override
    public Collection<UUID> filterPlayers(Collection<UUID> players) {
        if (!enabled) return players;
        return players.stream()
                .filter(playerId -> !isBanned(playerId))
                .toList();
    }

}
