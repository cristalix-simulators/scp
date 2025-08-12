package dev.matswuuu.scp.item.camouflage.listener;

import dev.matswuuu.scp.item.camouflage.CamouflageRoleSelectionMenu;
import dev.matswuuu.scp.item.camouflage.payload.CamouflageSelectionMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class CamouflageSelectionOpenPayloadListener
        implements PayloadListener<CamouflageSelectionMenuPayload> {

    @Override
    public Class<CamouflageSelectionMenuPayload> getObjectType() {
        return CamouflageSelectionMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.CAMOUFLAGE_SELECTION_OPEN;
    }

    @Override
    public void onMessageReceived(CamouflageSelectionMenuPayload payload) {
        val menu = new CamouflageRoleSelectionMenu(payload.getRoles());
        menu.open();
    }

}
