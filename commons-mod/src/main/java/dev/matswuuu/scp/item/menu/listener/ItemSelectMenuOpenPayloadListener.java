package dev.matswuuu.scp.item.menu.listener;

import dev.matswuuu.scp.item.menu.ItemSelectMenu;
import dev.matswuuu.scp.item.menu.payload.ItemSelectMenuOpenPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class ItemSelectMenuOpenPayloadListener
        implements PayloadListener<ItemSelectMenuOpenPayload> {

    @Override
    public Class<ItemSelectMenuOpenPayload> getObjectType() {
        return ItemSelectMenuOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.ITEM_SELECT_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(ItemSelectMenuOpenPayload payload) {
        if (Enginex.getCurrentScreen() != null) return;

        val itemMap = payload.getItemMap();
        new ItemSelectMenu(itemMap).open();
    }

}
