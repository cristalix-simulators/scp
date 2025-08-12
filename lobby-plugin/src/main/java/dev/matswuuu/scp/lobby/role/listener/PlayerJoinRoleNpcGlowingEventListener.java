package dev.matswuuu.scp.lobby.role.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.entity.data.glowing.EntityGlowing;
import gg.cristalix.wada.component.entity.data.glowing.EntityGlowingFlag;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinRoleNpcGlowingEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    Wada wada;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var glowingManager = wada.getEntityManager().getGlowingManager();
        var npcs = wada.getFlexibleNPCManager().getNpcById().values();
        var player = event.getPlayer();

        for (var npc : npcs) {
            if (!npc.hasMetadata("role")) continue;

            var npcData = npc.getNpcData();
            if (!StringUtils.isEmpty(npcData.getModelResourcePath())) continue;

            var entityGlowing = EntityGlowing.builder()
                    .color(Palette.RED_62)
                    .entityId(npcData.getEntityId())
                    .flags(EntityGlowingFlag.ONLY_HOVERING)
                    .build();
            glowingManager.setGlowing(entityGlowing, player);
        }
    }

}
