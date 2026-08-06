package dev.matswuuu.scp.hud;

import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.hud.element.StatsContainer;
import dev.matswuuu.scp.hud.element.UsingItemElement;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.message.MessageService;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.render.context.type.Overlay;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HudService implements Bean {

    @Getter
    StatsContainer hud = new StatsContainer();

    @Override
    public void init() {
        Overlay.add(hud);

        MessageService.registerListener(ModTransfer.class, SCPChannel.ITEM_USE, data -> {
            val nbt = data.readString();
            val text = data.readString();
            val duration = data.readLong();
            addUsingItem(nbt, text, duration);
        });

        MessageService.registerListener(ModTransfer.class, SCPChannel.ITEM_REMOVE, data -> {
            val nbt = data.readString();
            removeUsingItem(nbt);
        });

        MessageService.registerListener(ModTransfer.class, SCPChannel.ADD_CORROSION, data -> {
            hud.getStaminaBar().getBar().setColor(Palette.BLACK);
        });

        MessageService.registerListener(ModTransfer.class, SCPChannel.REMOVE_CORROSION, data -> {
            hud.getStaminaBar().getBar().setColor(Palette.YELLOW);
        });
    }

    public void addUsingItem(String nbt, String text, long duration) {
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