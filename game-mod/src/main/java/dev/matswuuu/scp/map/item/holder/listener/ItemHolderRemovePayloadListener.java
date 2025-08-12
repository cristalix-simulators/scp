package dev.matswuuu.scp.map.item.holder.listener;

import com.google.gson.JsonObject;
import dev.matswuuu.scp.map.item.holder.ItemHolderService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.util.JsonUtils;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemHolderRemovePayloadListener implements PayloadListener<JsonObject> {

    ItemHolderService itemHolderService;

    @Override
    public String getChannel() {
        return SCPChannel.ITEM_HOLDER_REMOVE;
    }

    @Override
    public Class<JsonObject> getObjectType() {
        return JsonObject.class;
    }

    @Override
    public void onMessageReceived(JsonObject payload) {
        val pos = JsonUtils.GSON.fromJson(payload.get("pos"), V3.class);
        itemHolderService.removeHolder(pos);
    }

}
