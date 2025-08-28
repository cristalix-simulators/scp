package dev.matswuuu.scp.match;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.util.TextUtil;
import lombok.val;

import java.util.Map;

public class ActiveMatchElement extends VerticalLayout {

    public ActiveMatchElement(MatchData matchData, ActiveMatchInfoModal infoModal) {
        val mapData = matchData.getMapData();
        val schemeData = mapData.getSchemeData();
        val title = String.format(I18nPattern.MAP_NAME, schemeData.getName());
        val titleText = new Text(title)
                .setAutoSkip(184)
                .setColor(Palette.BLUE_LIGHT)
                .setPos(new V3(14, 8));
        val playtimeText = new Text()
                .setPos(new V3(-14, 8))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        playtimeText.registerEvent(PreTickEvent.class, event -> {
            val passed = (System.currentTimeMillis() - matchData.getStartTime()) / 1000;
            val minutes = passed / 60;
            val seconds = passed % 60;
            val formatted = String.format("\uE0C4 %02d:%02d", minutes, seconds);
            playtimeText.setValue(formatted);
        });

        val titleCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.BLACK_62)
                .setSize(new V3(326, 8 + titleText.getSize().getY() + 8))
                .addChild(titleText, playtimeText);

        val image = new Image()
                .setCarveSize(4)
                .setCarveCorners(true, true, false, false)
                .setOutline(2)
                .setOutlineColor(Palette.GRAY_28)
                .setSize(new V3(326, 118))
                .addChild(titleCarved);
        ImageUtil.setTexture(image, schemeData.getPreviewImagePath());

        val groupMap = matchData.getGroupMap();
        val groupLayout = new HorizontalLayout()
                .setSpacing(8)
                .setPos(new V3(14, 14))
                .addChild(getRoleText("§9", GameClass.MTF, groupMap))
                .addChild(getRoleText("§2", GameClass.CHAOS, groupMap))
                .addChild(getRoleText("§c", GameClass.SCP, groupMap));

        val spectateButton = new Button("\uE0F2")
                .setSize(new V3(38, 38))
                .setTooltip(SCPi18n.SCP_LOBBY_MENU_MATCH_SPECTATE_TOOLTIP);
        spectateButton.registerEvent(ButtonLeftActionEvent.class, event ->
                Enginex.getChat().sendChatMessage("/spectate " + matchData.getArenaId()));
        val infoButton = new Button("\uE384")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(38, 38))
                .setTooltip(SCPi18n.SCP_LOBBY_MENU_MATCH_INFO_TOOLTIP);
        infoButton.registerEvent(ButtonLeftActionEvent.class, event -> infoModal.open(matchData));

        val buttonLayout = new HorizontalLayout()
                .setSpacing(8)
                .setPos(new V3(-14, 14))
                .setOriginAndAlign(Relative.TOP_RIGHT)
                .addChild(spectateButton, infoButton);

        val bottomCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setSize(new V3(326, 68))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(groupLayout, buttonLayout);
        addChild(image, bottomCarved);
    }

    private Text getRoleText(String color, String group, Map<String, Integer> map) {
        val amount = map.getOrDefault(group, 0);
        val localized = String.format(I18nPattern.ROLE_GROUP, group);
        return new Text(localized, color + "\uE0F7 §r" + amount);
    }

}
