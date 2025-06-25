package dev.matswuuu.scp.hide;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.event.render.EntityRender;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class HideService implements Manager {

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(EntityRender.class, event -> {
            val entity = event.getEntity();
            if (!(entity instanceof EntityPlayer)) return;

            val player = (EntityPlayer) entity;
            if (player.isGlowing()) return;

            val nbt = player.getCustomNbt();
            if (nbt == null) return;

            if (nbt.getBoolean(ItemNBT.SCP_268)) {
                event.setCancelled(true);
            }
        });
    }

}
