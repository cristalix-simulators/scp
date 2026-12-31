package dev.matswuuu.scp.match;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.match.payload.OpenActiveMatchMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.Comparator;
import java.util.List;

public class ActiveMatchMenu extends GuiScreenResize<CarvedRectangle> {

    public ActiveMatchMenu(List<MatchData> gameDataList) {
        super(new CarvedRectangle());

        val titleText = new Text(SCPi18n.SCP_LOBBY_MENU_MATCH_TITLE)
                .setPos(new V3(14, 14));
        val closeText = new Text("\uE0EC")
                .setPos(new V3(-14, 14))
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

        val gamesScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(1018 - 14, 586))
                .setPos(new V3(14, 14 + titleText.getSize().getY() + 14));
        gamesScroll.getLayout()
                .setColumns(3)
                .setSpacing(14);
        gamesScroll.getHandle()
                .setColor(Palette.GREY_62);
        gamesScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val infoModal = new ActiveMatchInfoModal(this);
        if (gameDataList.isEmpty()) {
            val text = new Text(SCPi18n.SCP_LOBBY_MENU_MATCH_NO_MATCHES)
                    .setScale(1.48)
                    .setOriginAndAlign(Relative.CENTER);
            rootAddChild(text);
        } else {
            rootAddChild(gamesScroll);
            for (val data : gameDataList) {
                val element = new ActiveMatchElement(data, infoModal);
                gamesScroll.addChild(element);
            }
        }

        addModal(infoModal);
        setModalAlpha(0.62);
        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setSize(gamesScroll.getSize().add(new V3(28 + 14, 28 + 14 + titleText.getSize().getY())))
                .setColor(Palette.GREY_DARK_62)
                .addChild(titleText, closeText);
    }

    public static void init() {
        MessageService.registerListener(
                OpenActiveMatchMenuPayload.class, SCPChannel.MATCH_MENU_OPEN,
                payload -> {
                    if (Enginex.getCurrentScreen() instanceof ActiveMatchMenu) return;
                    val matches = payload.getMatches();
                    matches.sort(Comparator.comparingLong(MatchData::getStartTime));
                    new ActiveMatchMenu(matches).open();
                }
        );
    }

}
