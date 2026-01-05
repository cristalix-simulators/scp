package dev.matswuuu.scp.tooltip;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.ItemTooltipRender;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.math.V3;

@Component
public class ItemTooltipRenderCustomEventListener implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ItemTooltipRender.class, event -> {
            val item = event.getStack();
            val nbt = item.getTagCompound();
            if (nbt == null) return;
            if (!nbt.hasKey(SCPNBT.GAME)) return;

            event.setCancelled(true);
            ItemTooltip.INSTANCE.setItemStack(item);
            ItemTooltip.INSTANCE.updateTooltipPosition(new V3(event.getX(), event.getY()));
        });
    }

}
