package dev.matswuuu.scp.plugin.player;

import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public interface SessionPlayerService {

    SCPPlayer getSessionPlayer(UUID playerId);

    default SCPPlayer getSessionPlayer(Player player) {
        return getSessionPlayer(player.getUniqueId());
    }

    void updateTagsFor(SCPPlayer viewer);

    void updateTagsOf(SCPPlayer target);

    void setNameTags(SCPPlayer scpPlayer, List<String> tags);

}
