package dev.matswuuu.scp.map.item.holder.listener;

import dev.matswuuu.scp.map.item.holder.ItemHolderService;
import dev.matswuuu.scp.map.item.holder.payload.ItemHolderUpdatePayload;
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
public class ItemHolderUpdatePayloadListener implements PayloadListener<ItemHolderUpdatePayload> {

    ItemHolderService itemHolderService;

    @Override
    public String getChannel() {
        return SCPChannel.ITEM_HOLDER_UPDATE;
    }

    @Override
    public Class<ItemHolderUpdatePayload> getObjectType() {
        return ItemHolderUpdatePayload.class;
    }

    @Override
    public void onMessageReceived(ItemHolderUpdatePayload payload) {
        itemHolderService.updateHolder(BlockUtil.v3(payload.getPos()), payload.getAmount());
    }

}
