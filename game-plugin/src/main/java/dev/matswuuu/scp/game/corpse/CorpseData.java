package dev.matswuuu.scp.game.corpse;

import dev.matswuuu.sprukkit.wada.npc.SprukkitNPC;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import ru.cristalix.wada.module.flexiblenpc.IFlexibleNPC;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class CorpseData {

    private static final int MAX_DISTANCE = 2;

    UUID ownerId;
    UUID killer;
    SprukkitNPC npc;
    long spawnTime = System.currentTimeMillis();

    /**
     * Время, когда другой игрок начал возрождать труп
     */
    @NonFinal
    long revivalTime;

    public boolean isNear(Player player) {
        var distance = player.getLocation().distanceSquared(npc.getLocation());
        return distance <= MAX_DISTANCE * MAX_DISTANCE;
    }

}
