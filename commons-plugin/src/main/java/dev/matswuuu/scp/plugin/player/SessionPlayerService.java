package dev.matswuuu.scp.plugin.player;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public interface SessionPlayerService {

    SCPPlayer getSessionPlayer(UUID playerId);

    default SCPPlayer getSessionPlayer(Player player) {
        return getSessionPlayer(player.getUniqueId());
    }

}
