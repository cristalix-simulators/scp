package dev.matswuuu.scp.map.item.holder.listener;

import dev.matswuuu.scp.map.item.holder.ItemHolderService;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderRemovePayload;
import dev.matswuuu.scp.util.BlockUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemHolderRemovePayloadListener implements PayloadListener<ItemHolderRemovePayload> {

    ItemHolderService itemHolderService;

    @Override
    public String getChannel() {
        return SCPChannel.ITEM_HOLDER_REMOVE;
    }

    @Override
    public Class<ItemHolderRemovePayload> getObjectType() {
        return ItemHolderRemovePayload.class;
    }

    @Override
    public void onMessageReceived(ItemHolderRemovePayload payload) {
        itemHolderService.removeHolder(BlockUtil.v3(payload.getPos()));
    }

}
