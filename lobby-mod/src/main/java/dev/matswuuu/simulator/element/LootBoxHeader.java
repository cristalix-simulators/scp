package dev.matswuuu.simulator.element;

import dev.matswuuu.simulator.LootBoxMenu;
import dev.matswuuu.simulator.LootBoxSettings;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

@Getter
public class LootBoxHeader extends Container {

    private final Text balanceText;
    private final Text closeText;

    public LootBoxHeader(LootBoxMenu menu) {
        this.balanceText = new Text();
        this.closeText = new Text("\uE0EC");
        closeText.registerEvent(HoverEvent.class, event -> {
            SimpleAnimation.playColor(
                    closeText,
                    event.isHover() ? Palette.GRAY_LIGHT : Palette.WHITE,
                    Animation.DEFAULT_ANIMATION_SPEED,
                    event.isHover() ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION
            );
        });
        closeText.registerEvent(MouseLeftClickEvent.class, event -> menu.close());

        LootBoxSettings settings = menu.getSettings();
        Text titleText = new Text(settings.getTitle());
        HorizontalLayout rightLayout = new HorizontalLayout()
                .setSpacing(10)
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(balanceText, closeText);

        addChild(titleText, rightLayout);
        setSize(new V3(0, 16));
    }

}
