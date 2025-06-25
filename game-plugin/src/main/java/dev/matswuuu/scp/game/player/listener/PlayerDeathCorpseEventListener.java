package dev.matswuuu.scp.game.player.listener;

import dev.matswuuu.scp.game.corpse.CorpseService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.service.wada.npc.FlexibleNpcService;
import dev.matswuuu.sprukkit.wada.npc.DefaultSprukkitNPC;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Material;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import ru.cristalix.core.p13n.IP13nService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.wada.module.npc.NpcState;

import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDeathCorpseEventListener
        implements BukkitEventListener<PlayerDeathEvent> {

    CorpseService corpseService;

    @Async
    @Override
    public void onEvent(PlayerDeathEvent event) {
        var player = event.getEntity();
        var killer = player.getKiller();
        var original = player.getLocation().clone();
        var location = original.clone();
        while (location.getBlock().getType().isSolid()) {
            location = location.subtract(0, 0.5, 0);
            if (location.getY() == 0) {
                location = original.clone();
                break;
            }
        }

        location.setYaw(original.getYaw() + RandomUtils.nextFloat(0, 70) - 35);
        location.setPitch(RandomUtils.nextFloat(25, 75));
        corpseService.spawnCorpse(player, killer == null ? null : killer.getUniqueId(), location);
    }

}
