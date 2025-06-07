package dev.matswuuu.scp.hud.element;

import dev.matswuuu.scp.util.SCPi18n;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ProgressBarUpdateEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

import java.text.DecimalFormat;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UsingItemElement extends HorizontalLayout {

    private static final DecimalFormat FORMAT = new DecimalFormat("#.#");

    ProgressBar progressBar;

    public UsingItemElement(String itemNbt, long duration) {
        val itemStack = ItemBuilder.builder(Item.of(337))
                .tagInfo("scp", itemNbt)
                .get();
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
            val seconds = event.getProgress() * duration / 1_000;
            progressBar.setText(I18n.of(SCPi18n.SCP_ELEMENT_CONSUMABLE_TIME_REMAINING, FORMAT.format(seconds)));
        });

        setSpacing(4);
        setOriginAndAlign(Relative.CENTER);
        addChild(itemLayout, progressBar);
    }

}
