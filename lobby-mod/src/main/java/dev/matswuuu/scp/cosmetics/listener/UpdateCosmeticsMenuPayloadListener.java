package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.scp.cosmetics.payload.UpdateCosmeticsMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class UpdateCosmeticsMenuPayloadListener
        implements PayloadListener<UpdateCosmeticsMenuPayload> {

    @Override
    public Class<UpdateCosmeticsMenuPayload> getObjectType() {
        return UpdateCosmeticsMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_MENU_UPDATE;
    }

    @Override
    public void onMessageReceived(UpdateCosmeticsMenuPayload payload) {
        val cosmeticsMenu = CosmeticsMenu.get();
        cosmeticsMenu.setBalance(payload.getBalanceMap());
        cosmeticsMenu.setPurchased(payload.getPurchased());
        cosmeticsMenu.setSelectedMap(payload.getSelected());
    }

}
