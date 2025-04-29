package dev.matswuuu.scp.plugin.player;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SessionPlayerService {

    Map<UUID, SCPPlayer> players = new ConcurrentHashMap<>();

    public void addSessionPlayer(UUID playerId) {
        var sessionPlayer = new SCPPlayer(playerId);
        players.put(playerId, sessionPlayer);
    }

    public void removeSessionPlayer(UUID playerId) {
        players.remove(playerId);
    }

    public SCPPlayer getSessionPlayer(UUID playerId) {
        return players.get(playerId);
    }

    public SCPPlayer getSessionPlayer(Player player) {
        return getSessionPlayer(player.getUniqueId());
    }

}
