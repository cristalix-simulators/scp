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

    Map<UUID, SessionPlayer> players = new ConcurrentHashMap<>();

    public void addSessionPlayer(UUID playerId) {
        var sessionPlayer = new SessionPlayer(playerId);
        players.put(playerId, sessionPlayer);
    }

    public void removeSessionPlayer(UUID playerId) {
        players.remove(playerId);
    }

    public SessionPlayer getSessionPlayer(UUID playerId) {
        return players.get(playerId);
    }

    public SessionPlayer getSessionPlayer(Player player) {
        return getSessionPlayer(player.getUniqueId());
    }

}
