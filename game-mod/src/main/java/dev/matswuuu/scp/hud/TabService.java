package dev.matswuuu.scp.hud;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.listener.properties.ModPreInitializedPropertiesListener;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.network.PluginMessage;
import dev.xdark.clientapi.network.NetworkPlayerInfo;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.render.context.type.TabContext;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.stream.Collectors;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.player.PlayerHead;

@Component
public class TabService implements Manager {

    private int getPriority(NetworkPlayerInfo playerInfo) {
        val profile = playerInfo.getGameProfile();
        val properties = profile.getProperties().get("group.priority");
        if (properties.isEmpty()) return 0;
        val property = new ArrayList<>(properties).get(0);
        return Integer.parseInt(property.getValue());
    }

    @Override
    public void initialize() {
        val cristalixText = new Text("§9\uE0F7§7 0 §2\uE0F7§7 0 §c\uE0F7§7 0") // todo: change to real nums
                .setColor(MinecraftColor.MINECRAFT_7)
                .setOriginAndAlign(Relative.CENTER);
        val topCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.BLACK.alpha(0.72))
                .setOutlineColor(Palette.WHITE_28)
                .addChild(cristalixText);

        val playerListLayout = new GridLayout(LayoutPriority.VERTICAL, 8, 4)
                .setCarveSize(0)
                .setColor(Palette.BLACK_62);
        playerListLayout.registerEvent(PreTickEvent.class, event -> {
            val playerInfos = Enginex.getClientConnection().getPlayerInfos();
            val sorted = playerInfos.stream()
                    .sorted(Comparator.comparingInt(this::getPriority).reversed())
                    .collect(Collectors.toList());

            playerListLayout.clearChildren();
            var index = 0;
            for (val playerInfo : sorted) {
                val element = getPlayerElement(playerInfo, index++);
                if (element != null) playerListLayout.addChild(element);
            }
        });

        val rolesText = new Text("\uE215\uE216 §bCristalix §rSCP")
                .setOriginAndAlign(Relative.CENTER);
        val bottomCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setCarveOutlines(false, true, true, true)
                .setColor(Palette.BLACK.alpha(0.72))
                .setOutlineColor(Palette.WHITE_28)
                .addChild(rolesText);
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
        val skinImage = new PlayerHead(playerInfo.getGameProfile())
                .setSize(new V3(16, 16))
                .setPos(new V3(10, 0))
                .setOriginAndAlign(Relative.LEFT);
        val displayName = playerInfo.getDisplayName();
        if (displayName == null) return null; // When player just joined

        val nameText = new Text(displayName.getFormattedText())
                .setPos(new V3(34, 0))
                .setOriginAndAlign(Relative.LEFT);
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

}
