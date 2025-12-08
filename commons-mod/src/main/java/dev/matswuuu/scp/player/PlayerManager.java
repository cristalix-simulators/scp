package dev.matswuuu.scp.player;

import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.block.BlockRightClick;
import dev.xdark.clientapi.event.entity.PlayerJump;
import dev.xdark.clientapi.event.entity.PlayerSprint;
import dev.xdark.clientapi.event.inventory.WindowClick;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.event.render.RecipeBookRender;
import dev.xdark.clientapi.settings.KeyBinding;
import dev.xdark.clientapi.util.ActionResult;
import gg.cristalix.enginex.animation.Animation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.Enginex;
import lombok.val;

import java.util.Arrays;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlayerManager implements Manager {

    private static final List<Integer> DISABLED_SLOTS = Arrays.asList(0, 1, 2, 3, 4, 45);

    long unconfusedTime;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                SCPChannel.PLAYER_CONFUSE,
                long.class, duration -> setConfused(System.currentTimeMillis() + duration)
        );
    }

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
        Enginex.registerEvent(WindowClick.class, event -> {
            val slot = event.getSlot();
            event.setCancelled(DISABLED_SLOTS.contains(slot));
        });
        Enginex.registerEvent(BlockRightClick.class, event -> {
            val world = Enginex.getWorld();
            val position = event.getPosition();
            val blockState = world.getBlockState(position.getX(), position.getY(), position.getZ());
            val blockId = blockState.getBlock().getId();

            if (Constant.INTERACTION_DISABLE.contains(blockId)) {
                event.setResult(ActionResult.FAIL);
            }
        });
    }

    public void setConfused(long removeTime) {
        if (removeTime > this.unconfusedTime) {
            this.unconfusedTime = removeTime;
        }
    }

}
