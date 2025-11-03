package dev.matswuuu.scp.element;

import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;

public class CloseText extends Text {

    private CloseText() {
        super("\uE0EC");
        setOriginAndAlign(Relative.TOP_RIGHT);
        registerEvent(HoverEvent.class, event ->
                SimpleAnimation.playColor(
                        this,
                        event.isHover() ? Palette.GRAY_LIGHT : Palette.WHITE,
                        Animation.DEFAULT_ANIMATION_SPEED,
                        event.isHover() ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION
                )
        );
    }

    public CloseText(AbstractGuiScreen screen) {
        this();
        registerEvent(MouseLeftClickEvent.class, event -> screen.close());
    }

    public CloseText(GuiModal modal) {
        this();
        registerEvent(MouseLeftClickEvent.class, event -> modal.close());
    }

}
