package dev.matswuuu.scp.player;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.entity.PlayerSprint;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StaminaService implements Manager {

    boolean allowSprinting;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameLoop.class, event -> {
            val player = Enginex.getPlayer();
            val nbt = player.getCustomNbt();
            val stamina = nbt.getInteger("stamina");
            allowSprinting = stamina > 0;
            if (player.isSprinting()) player.setSprinting(allowSprinting);
        });
        Enginex.registerEvent(PlayerSprint.class, event -> {
            if (event.isSprinting()) {
                event.setSprinting(allowSprinting);
            }
        });
    }

}
