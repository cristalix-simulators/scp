package dev.matswuuu.scp.game.map.scp914.listener;

import dev.matswuuu.scp.game.map.scp914.SCP914Manager;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDropItemSCP914EventListener
        implements BukkitEventListener<PlayerDropItemEvent> {

    SchedulerService schedulerService;
    SCP914Manager scp914Manager;

    @Override
    public void onEvent(PlayerDropItemEvent event) {
        var item = event.getItemDrop();
        var playerId = event.getPlayer().getUniqueId();

        item.setPickupDelay(Short.MAX_VALUE);

        // Wait until item lands
        schedulerService.runTaskLater(() -> {
            item.setPickupDelay(10);

            var itemStack = item.getItemStack();
            var location = item.getLocation();
            var world = location.getWorld();
            var vector = location.toVector();

            var structures = scp914Manager.getStructures();
            for (var structure : structures) {
                if (!structure.getWorld().equals(world)) continue;

                var min = structure.getMinInputPos();
                var max = structure.getMaxInputPos();
                if (!vector.isInAABB(min, max)) continue;

                var mode = structure.getMode(playerId);
                if (!scp914Manager.hasRecipe(itemStack, mode)) return;

                NBTUtils.setUUID(item, SCPNBT.SCP_914_PLAYER, playerId);
                break;
            }
        }, 20);
    }

}
