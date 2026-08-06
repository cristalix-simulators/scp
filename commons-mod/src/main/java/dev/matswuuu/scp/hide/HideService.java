package dev.matswuuu.scp.hide;

import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.item.SCPNBT;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.render.EntityRender;
import gg.cristalix.enginex.Enginex;
import lombok.val;

public class HideService implements Bean {

    @Override
    public void init() {
        Enginex.registerEvent(EntityRender.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof EntityPlayer)) return;

            val player = (EntityPlayer) entity;
            if (player.isGlowing()) return;

            val nbt = player.getCustomNbt();
            if (nbt == null) return;

            if (nbt.getBoolean(SCPNBT.SCP_268)) {
                event.setCancelled(true);
            }
        });
    }

}
