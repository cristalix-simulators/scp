package dev.matswuuu.scp.map.item;

import dev.matswuuu.scp.map.item.payload.OpenMapItemMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;

@Component
public class OpenMapItemMenuPayloadListener
        implements PayloadListener<OpenMapItemMenuPayload> {

    @Override
    public Class<OpenMapItemMenuPayload> getObjectType() {
        return OpenMapItemMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.MAP_ITEM_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(OpenMapItemMenuPayload payload) {
        new MapItemMenu(payload).open();
    }

}
