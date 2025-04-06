package dev.matswuuu.scp.lobby.mod.tooltip;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.ItemTooltipRender;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.math.V3;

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
