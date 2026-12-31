package dev.matswuuu.simulator.element;

import dev.matswuuu.simulator.LootBoxReward;
import dev.matswuuu.simulator.LootBoxSettings;
import dev.matswuuu.simulator.event.LootBoxBanItemEvent;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.element.ButtonRightActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.text.DecimalFormat;

public class PreviewElement extends Button {

    private static final DecimalFormat FORMAT = new DecimalFormat("#.#######");
    public static final V3 SIZE = new V3(108, 138);

    private final LootBoxSettings settings;
    private final Image banImage;

    private boolean banned;

    public PreviewElement(LootBoxSettings settings, LootBoxReward reward) {
        this.settings = settings;

        AbstractElement<?> displayElement = reward.getDisplayElement().clone()
                .setSize(new V3(64, 64))
                .setPosY(36)
                .setOriginAndAlign(Relative.TOP);
        this.banImage = new Image(LootBoxSettings.BAN_TEXTURE)
                .setSize(new V3(64, 64))
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(false);

        Text probabilityText = new Text(FORMAT.format(reward.getProbability() * 100) + "%")
                .setOriginAndAlign(Relative.CENTER);

        CarvedRectangle probabilityCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setCarveOutlines(false, false, false, false)
                .setColor(Palette.BLACK_28)
                .setSize(new V3(SIZE.getX() - 4, 30))
                .setPosY(-2)
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(probabilityText);

        setOutlineGradientHeight(0.5);
        setOutlineGradientColor(settings.getRarityColorProvider().apply(reward));
        setButtonColor(settings.getButtonColor());
        setSize(SIZE);
        setOriginAndAlign(Relative.CENTER);
        addChild(displayElement, probabilityCarved, banImage);

        registerEvent(ButtonRightActionEvent.class, event -> setBanned(!banned));
    }

    public PreviewElement setBanned(boolean banned) {
        if (!settings.isEnableBan()) return this;

        this.banned = banned;
        banImage.setEnabled(banned);
        fireEvent(new LootBoxBanItemEvent(this, banned));
        return this;
    }

}
