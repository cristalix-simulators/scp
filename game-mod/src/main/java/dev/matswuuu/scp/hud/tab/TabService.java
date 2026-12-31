package dev.matswuuu.scp.hud.tab;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.tab.payload.TabUpdatePayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.xdark.clientapi.network.NetworkPlayerInfo;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.render.context.type.TabContext;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.*;
import java.util.stream.Collectors;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.player.PlayerHead;

@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class TabService implements Bean {

    Text groupsText;
    Set<UUID> players = Collections.emptySet();

    private int getPriority(NetworkPlayerInfo playerInfo) {
        val profile = playerInfo.getGameProfile();
        val properties = profile.getProperties().get("group.priority");
        if (properties.isEmpty()) return 0;
        val property = new ArrayList<>(properties).get(0);
        return Integer.parseInt(property.getValue());
    }

    private boolean isSpectator(NetworkPlayerInfo playerInfo) {
        val profile = playerInfo.getGameProfile();
        return profile.getProperties().containsKey("spectate");
    }

    private boolean canSeeSpectators() {
        val playerId = Enginex.getPlayer().getUniqueID();
        val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);
        return isSpectator(playerInfo);
    }

    @Override
    public void init() {
        MessageService.registerListener(
                TabUpdatePayload.class, SCPChannel.UPDATE_TAB,
                payload -> {
                    val groups = payload.getGroups();
                    this.players = payload.getPlayers();
                    updateGroups(groups);
                }
        );

        groupsText = new Text()
                .setColor(MinecraftColor.MINECRAFT_7)
                .setOriginAndAlign(Relative.CENTER);
        updateGroups(new HashMap<>());
        val topCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.BLACK.alpha(0.72))
                .setOutlineColor(Palette.WHITE_28)
                .addChild(groupsText);

        val playerListLayout = new GridLayout(LayoutPriority.VERTICAL, 8, 4)
                .setCarveSize(0)
                .setColor(Palette.BLACK_62);
        playerListLayout.registerEvent(PreTickEvent.class, event -> {
            val canSeeSpectators = canSeeSpectators();
            val playerInfos = Enginex.getClientConnection().getPlayerInfos();
            val sorted = playerInfos.stream()
                    .filter(playerInfo -> players.contains(playerInfo.getGameProfile().getId()))
                    .filter(playerInfo -> canSeeSpectators || !isSpectator(playerInfo))
                    .sorted(Comparator.comparingInt(this::getPriority).reversed())
                    .collect(Collectors.toList());

            playerListLayout.clearChildren();
            var index = 0;
            for (val playerInfo : sorted) {
                val element = getPlayerElement(playerInfo, index++);
                if (element != null) playerListLayout.addChild(element);
            }
        });

        val cristalixText = new Text(SCPi18n.SCP_GAME_TAB_TOOLTIP)
                .setOriginAndAlign(Relative.CENTER);
        val bottomCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setCarveOutlines(false, true, true, true)
                .setColor(Palette.BLACK.alpha(0.72))
                .setOutlineColor(Palette.WHITE_28)
                .addChild(cristalixText);
        val rootElement = new VerticalLayout()
                .setInset(4)
                .setPos(new V3(0, 16))
                .setOriginAndAlign(Relative.TOP)
                .addChild(topCarved, playerListLayout, bottomCarved);

        playerListLayout.registerEvent(LayoutRescaleEvent.class, event -> {
            val x = event.getElement().getSize().getX();
            topCarved.setSize(new V3(x, 32));
            bottomCarved.setSize(new V3(x, 32));
        });

        TabContext.add(rootElement);
        TabContext.get().setDisableVanillaTabList(true);
    }

    private CarvedRectangle getPlayerElement(NetworkPlayerInfo playerInfo, int index) {
        val url = String.format("https://webdata.c7x.dev/textures/skin/%s", playerInfo.getGameProfile().getId());
        val skinImage = new PlayerHead(url)
                .setSize(new V3(16, 16))
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val displayName = playerInfo.getDisplayName();
        if (displayName == null) return null;

        val nameText = new Text()
                .setPos(new V3(34, 0))
                .setOriginAndAlign(Relative.LEFT);
        if (isSpectator(playerInfo)) {
            nameText.setValue("\uE0F2 " + displayName.getFormattedText())
                    .setAlpha(0.8);
        } else {
            nameText.setValue(displayName.getFormattedText());
        }

        val pingText = new Text(String.valueOf(playerInfo.getResponseTime()))
                .setColor(MinecraftColor.MINECRAFT_7)
                .setPos(new V3(-10, 0))
                .setOriginAndAlign(Relative.RIGHT);
        return new CarvedRectangle()
                .setCarveSize(0)
                .setSize(new V3(300, 32))
                .setColor(index % 2 == 0 ? Palette.WHITE_0 : Palette.BLACK.alpha(0.28))
                .setCarveOutlines(false, true, true, true)
                .setOutlineColor(Palette.WHITE_28)
                .addChild(skinImage, nameText, pingText);
    }

    public void updateGroups(Map<String, Integer> groups) {
        groupsText.setValue(I18n.of(SCPi18n.SCP_GAME_TAB_ROLES,
                groups.getOrDefault(GameClass.MTF, 0),
                groups.getOrDefault(GameClass.CHAOS, 0),
                groups.getOrDefault(GameClass.SCP, 0))
        );
    }

}