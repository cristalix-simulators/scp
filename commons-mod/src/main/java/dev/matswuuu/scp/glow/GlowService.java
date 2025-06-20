package dev.matswuuu.scp.glow;

import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityPlayer;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import lombok.val;

@Component
public class GlowService implements Manager {

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                SCPChannel.GLOW,
                data -> {
                    val entityId = data.readInt();
                    val entity = (EntityPlayer) Enginex.getWorld().getEntity(entityId);

                    if (entity != null) {
                        entity.setGlowing(true);
                        entity.setGlowColor(Palette.RED.getDecimal());
                    }
                }
        );
    }

}
