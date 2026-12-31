package dev.matswuuu.scp.match;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ActiveMatchInfoModal extends GuiModal {

    private static final double SIZE_X = 352;
    private static final double SIZE_Y = 382;

    VerticalScrollView<VerticalLayout> scroll;

    public ActiveMatchInfoModal(GuiScreenResize<?> screen) {
        val titleText = new Text(SCPi18n.SCP_LOBBY_MENU_MATCH_INFO_TITLE);
        val closeText = new Text("\uE0EC")
                .setOriginAndAlign(Relative.TOP_RIGHT);
        closeText.registerEvent(HoverEvent.class, event ->
                SimpleAnimation.playColor(
                        closeText,
                        event.isHover() ? Palette.GRAY_LIGHT : Palette.WHITE,
                        Animation.DEFAULT_ANIMATION_SPEED,
                        event.isHover() ? Animation.DEFAULT_OUT_ANIMATION : Animation.DEFAULT_IN_ANIMATION
                )
        );
        closeText.registerEvent(MouseLeftClickEvent.class, event -> close());
        val header = new Container()
                .setSize(new V3(SIZE_X, 16))
                .addChild(titleText, closeText);

        scroll = new VerticalScrollView<>(VerticalLayout.class)
                .setSize(new V3(SIZE_X, SIZE_Y));
        scroll.getHandle()
                .setColor(Palette.GREY_62);
        scroll.getBar()
                .setPos(new V3(-4, 0))
                .setColor(Palette.GREY_DARK_62);

        val rootElement = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(header, scroll);

        addChild(rootElement);
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                rootElement.setScale(screen.getScaleModal() * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                rootElement.setScale(screen.getScaleModal() * (1 - 0.5 * progress)));
    }

    public void open(MatchData matchData) {
        scroll.clearChildren();
        for (val e : matchData.getPlayerRoleMap().entrySet()) {
            val playerName = e.getKey();
            val roleName = String.format(I18nPattern.ROLE_NAME, e.getValue());
            val element = new Text(I18n.of(SCPi18n.SCP_LOBBY_MENU_MATCH_PLAYER_ROLE, playerName, roleName));
            scroll.addChild(element);
        }

        open();
    }

}
