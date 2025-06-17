package dev.matswuuu.scp.hud;

import dev.matswuuu.scp.hud.element.StatsContainer;
import dev.matswuuu.scp.hud.element.UsingItemElement;
import dev.matswuuu.scp.player.PlayerManager;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.render.context.type.Overlay;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HudService implements Manager {

    @Getter
    StatsContainer hud = new StatsContainer();
    PlayerManager playerManager;

    @Override
    public void initialize() {
        Overlay.add(hud);
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                SCPChannel.CONSUMABLE_ITEM_USE,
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
