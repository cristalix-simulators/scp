package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsMenu;
import dev.matswuuu.scp.cosmetics.payload.OpenCosmeticsMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.val;

@Component
public class OpenCosmeticsMenuPayloadListener
        implements PayloadListener<OpenCosmeticsMenuPayload> {

    @Override
    public Class<OpenCosmeticsMenuPayload> getObjectType() {
        return OpenCosmeticsMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return SCPChannel.COSMETICS_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(OpenCosmeticsMenuPayload payload) {
        val cosmeticsMenu = CosmeticsMenu.get();
        cosmeticsMenu.setCurrencyMap(payload.getCurrencyMap());
        cosmeticsMenu.open(payload.getCategoryNames());
    }

}
