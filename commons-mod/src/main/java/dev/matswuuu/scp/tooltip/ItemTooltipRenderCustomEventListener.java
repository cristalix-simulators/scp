package dev.matswuuu.scp.tooltip;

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
        val tooltip = new ItemTooltip();
        PostOverlay.add(tooltip.getElement());

        Enginex.registerEvent(ItemTooltipRender.class, event -> {
            val item = event.getStack();
            val nbt = item.getTagCompound();
            if (nbt == null) return;

            event.setCancelled(true);
            tooltip.setItemStack(item);
            tooltip.updateTooltipPosition(new V3(event.getX(), event.getY()));
        });
    }

}
