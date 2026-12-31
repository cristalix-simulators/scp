package dev.matswuuu.scp.hud.element;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.util.TimeFormatter;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import dev.xdark.clientapi.nbt.NBTTagString;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.event.element.ProgressBarUpdateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.text.DecimalFormat;

import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UsingItemElement extends HorizontalLayout {

    ProgressBar progressBar;

    public UsingItemElement(String itemNbt, String text, long duration) {
        ItemStack itemStack = ItemStack.of(Item.of(337), 1, 0);
        itemStack.setTagInfo(SCPNBT.TEXTURE_KEY, NBTTagString.of(itemNbt));
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(24, 24));
        val itemLayout = new VerticalLayout()
                .setInset(6)
                .setCarveSize(2)
                .setColor(Palette.BLACK_62)
                .addChild(itemRender);

        progressBar = new ProgressBar(1, 0, Palette.BLUE)
                .setCarveSize(2)
                .setSize(new V3(248, 24));
        progressBar.setTimer(duration);
        progressBar.registerEvent(ProgressBarUpdateEvent.class, event -> {
            val millis = (long) (event.getProgress() * duration);
            val time = TimeFormatter.ofMilliseconds(millis)
                    .format(new DecimalFormat("#.#"))
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .with(TimeFormatter.TimeField.MILLISECOND)
                    .get();
            progressBar.setText(I18n.of(SCPi18n.SCP_GAME_HUD_ITEM_USE, text, time));
        });

        setSpacing(4);
        setId(itemNbt);
        setOriginAndAlign(Relative.CENTER);
        addChild(itemLayout, progressBar);
    }

}
