package dev.matswuuu.scp.player;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.event.render.BlockLayerRender;
import dev.xdark.clientapi.event.render.EntityRender;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.particle.system.parser.ParticleRuntimeTest;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OptimizationService implements Manager {

    private static final int MAX_AFK = 10_000;

    Location lastLocation;
    long afkTime;
    boolean state;

    @Override
    public void registerEvents(EventManager eventManager) {
        val player = Enginex.getPlayer();
        if (!player.getName().contains("matswuuu")) return;

        Enginex.registerEvent(ChatSend.class, event -> {
            val message = event.getMessage();
            if (message.startsWith("opt ")) {
                state = Boolean.parseBoolean(message.replace("opt ", ""));
                event.setCancelled(true);
            }
        });
        Enginex.registerEvent(GameLoop.class, event -> {
            val location = EntityUtil.getPlayerLocation();
            if (location.equals(lastLocation)) {
                afkTime += 1;
            } else {
                afkTime = 0;
                lastLocation = location;
            }
        });

        Enginex.registerEvent(BlockLayerRender.class, event -> event.setCancelled(afkTime > MAX_AFK || state));
        Enginex.registerEvent(EntityRender.class, event -> event.setCancelled(afkTime > MAX_AFK || state));
    }

}
