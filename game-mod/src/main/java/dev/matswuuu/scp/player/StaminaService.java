package dev.matswuuu.scp.player;

import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.item.SCPNBT;
import dev.xdark.clientapi.event.entity.PlayerSprint;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class StaminaService implements Bean {

    boolean allowSprinting;

    @Override
    public void init() {
        Enginex.registerEvent(GameLoop.class, event -> {
            val player = Enginex.getPlayer();
            val nbt = player.getCustomNbt();
            val stamina = nbt.getInteger(SCPNBT.STAMINA);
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