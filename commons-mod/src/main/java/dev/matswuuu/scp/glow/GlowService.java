package dev.matswuuu.scp.glow;

import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.timer.task.CancellableTask;
import gg.cristalix.enginex.timer.task.ScheduledTask;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlowService implements Manager {

    Map<Integer, ScheduledTask> tasks = new HashMap<>();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                SCPChannel.GLOW,
                data -> {
                    val entityId = data.readInt();
                    val seconds = data.readLong() / 1_000;
                    val entity = (EntityPlayer) Enginex.getWorld().getEntity(entityId);
                    if (entity == null) return;

                    entity.setGlowing(true);
                    entity.setGlowColor(Palette.RED.getDecimal());
                    val task = Enginex.getTimerManager().after(seconds, self -> entity.setGlowing(false));
                    val old = tasks.put(entityId, task);
                    if (old != null) old.cancel();
                }
        );
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> {
            val player = Enginex.getPlayer();
            // We should update glowing because if player changes
            // world it resets
            if (tasks.containsKey(player.getEntityId())) {
                player.setGlowing(true);
                player.setGlowColor(Palette.RED.getDecimal());
            }
        });
    }

}
