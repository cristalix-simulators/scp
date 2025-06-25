package dev.matswuuu.scp.hud;

import dev.matswuuu.scp.hud.element.StatsContainer;
import dev.matswuuu.scp.hud.element.UsingItemElement;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.color.palette.Palette;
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

    @Override
    public void initialize() {
        Overlay.add(hud);
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                SCPChannel.ITEM_USE,
                AdvancedByteBuf.class, this::addUsingItem
        );
        modTransferManager.registerChannel(
                SCPChannel.ITEM_REMOVE,
                String.class, this::removeUsingItem
        );
        modTransferManager.registerChannel(
                SCPChannel.ADD_CORROSION,
                data -> hud.getStaminaBar().getBar().setColor(Palette.BLACK)
        );
        modTransferManager.registerChannel(
                SCPChannel.REMOVE_CORROSION,
                data -> hud.getStaminaBar().getBar().setColor(Palette.YELLOW)
        );
    }

    public void addUsingItem(AdvancedByteBuf data) {
        val nbt = data.readString();
        val text = data.readString();
        val duration = data.readLong();
        val element = new UsingItemElement(nbt, text, duration);

        val layout = hud.getUsingItemLayout();
        removeUsingItem(nbt);
        layout.addChild(element);
    }

    public void removeUsingItem(String nbt) {
        val layout = hud.getUsingItemLayout();
        val current = layout.getElementById(nbt);
        layout.removeChild(current);
    }

}
