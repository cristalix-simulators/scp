package dev.matswuuu.scp.hud;

import dev.matswuuu.scp.hud.element.BottomHud;
import dev.matswuuu.scp.hud.element.UsingItemElement;
import dev.matswuuu.scp.player.PlayerManager;
import dev.matswuuu.scp.util.MessageChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.render.context.type.Overlay;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HudService implements Manager {

    BottomHud hud = new BottomHud();
    PlayerManager playerManager;

    @Override
    public void initialize() {
        Overlay.add(hud);
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.CONSUMABLE_ITEM_USE,
                AdvancedByteBuf.class, this::addUsingItem
        );
    }

    public void addUsingItem(AdvancedByteBuf data) {
        val itemNbt = data.readString();
        val duration = data.readLong();
        val element = new UsingItemElement(itemNbt, duration);
        hud.getUsingItemLayout().addChild(element);

        playerManager.setConfused(System.currentTimeMillis() + duration);
    }

}
