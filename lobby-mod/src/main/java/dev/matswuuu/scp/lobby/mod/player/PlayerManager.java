package dev.matswuuu.scp.lobby.mod.player;

import dev.matswuuu.scp.util.MessageChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.entity.PlayerJump;
import dev.xdark.clientapi.event.entity.PlayerSprint;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlayerManager implements Manager {

    long unconfusedTime;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameTickPre.class, event -> {
            if (System.currentTimeMillis() > unconfusedTime) unconfusedTime = 0;
        });
        Enginex.registerEvent(PlayerJump.class, event ->
                event.setCancelled(unconfusedTime > 0)
        );
        Enginex.registerEvent(PlayerSprint.class, event ->
                event.setSprinting(event.isSprinting() && unconfusedTime == 0)
        );
    }

    public void setConfused(long removeTime) {
        if (removeTime > this.unconfusedTime) {
            this.unconfusedTime = removeTime;
        }
    }

}
