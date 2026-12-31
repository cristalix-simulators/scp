package dev.matswuuu.simulator.element;

import dev.matswuuu.simulator.LootBoxReward;
import dev.matswuuu.simulator.LootBoxSettings;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

public class SlotElement extends CarvedRectangle {

    public static final V3 SIZE = new V3(100, 100);

    @Getter
    private final Image spinImage;

    public SlotElement(LootBoxSettings settings, LootBoxReward reward) {
        this.spinImage = new Image(LootBoxSettings.SPIN_TEXTURE)
                .setSize(new V3(128, 128))
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(false);
        spinImage.registerEvent(PreRenderEvent.class, event -> {
            float ticks = Enginex.getPartialTicks();
            spinImage.addRotation(0, 0, ticks * 0.75);
        });

        AbstractElement<?> displayElement = reward.getDisplayElement().clone()
                .setSize(new V3(64, 64))
                .setPos(new V3())
                .setOriginAndAlign(Relative.CENTER);

        setOutlineGradientHeight(0.5);
        setOutlineGradientColor(settings.getRarityColorProvider().apply(reward));
        setColor(settings.getBackgroundColor());
        setSize(SIZE);
        addChild(spinImage, displayElement);
    }

}
