package dev.matswuuu.scp.player;

import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.util.Constant;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.MessageService;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.block.BlockRightClick;
import dev.xdark.clientapi.event.entity.PlayerJump;
import dev.xdark.clientapi.event.entity.PlayerSprint;
import dev.xdark.clientapi.event.entity.Travel;
import dev.xdark.clientapi.event.inventory.WindowClick;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.event.render.RecipeBookRender;
import dev.xdark.clientapi.settings.KeyBinding;
import dev.xdark.clientapi.util.ActionResult;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Arrays;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlayerManager implements Bean {

    private static final List<Integer> DISABLED_SLOTS = Arrays.asList(0, 1, 2, 3, 4, 45);

    long unconfusedTime;

    @Override
    public void init() {
        ModTransfer.registerChannel(SCPChannel.PLAYER_CONFUSE, data -> {
            val duration = data.readLong();
            setConfused(System.currentTimeMillis() + duration);
        });
        ModTransfer.registerChannel(SCPChannel.FLASH_GRENADE_EXPLODE, data -> {
            val displayTime = data.readLong() * 1_000;
            setConfused(System.currentTimeMillis() + displayTime);
        });

        Enginex.registerEvent(GameTickPre.class, event -> {
            if (System.currentTimeMillis() > unconfusedTime) unconfusedTime = 0;
        });
        Enginex.registerEvent(Travel.class, event -> {
            EntityPlayerSP player = Enginex.getPlayer();
            if (player != null && event.getEntity() == player && player.isOnLadder()) {
                event.setY(0);
            }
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
