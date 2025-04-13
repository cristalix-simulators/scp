package dev.matswuuu.scp.lobby.mod.hud;

import dev.matswuuu.scp.lobby.mod.hud.element.BottomHud;
import dev.matswuuu.scp.lobby.mod.hud.element.UsingItemElement;
import dev.matswuuu.scp.lobby.mod.player.PlayerManager;
import dev.matswuuu.scp.util.MessageChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.event.element.ProgressBarTimerTickEvent;
import ru.cristalix.enginex.event.element.ProgressBarUpdateEvent;
import ru.cristalix.enginex.event.tick.PostTickEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.color.Palette;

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
