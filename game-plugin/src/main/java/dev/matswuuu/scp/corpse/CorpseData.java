package dev.matswuuu.scp.corpse;

import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;

import java.util.UUID;

@Data
public class CorpseData {

    private static final int MAX_DISTANCE = 2;

    private final UUID ownerId;
    private final UUID killer;
    private final boolean killedBySCP;
    private final FlexibleNPC npc;
    private final long spawnTime = System.currentTimeMillis();
    private final long removeTime;

    /**
     * Время, когда другой игрок начал возрождать труп
     */
    private long revivalTime;

    public boolean isNear(Player player) {
        var distance = player.getLocation().distanceSquared(npc.getLocation());
        return distance <= MAX_DISTANCE * MAX_DISTANCE;
    }

}
