package dev.matswuuu.scp.cosmetics.element.item;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.Currency;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.payload.RemoveCosmeticsPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.element.ButtonActionEvent;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.Map;

public class DefaultCosmeticsItemElement extends Button {

    public DefaultCosmeticsItemElement(CosmeticsType type) {
        val text = new Text("\uE0EC")
                .setScale(4)
                .setPos(new V3(8, 70))
                .setOriginAndAlign(Relative.TOP);
        val removeButton = new Button(SCPi18n.SCP_LOBBY_COSMETICS_REMOVE)
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(200 - 28, 38))
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM);
        removeButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val payload = new RemoveCosmeticsPayload(type);
            MessageService.get().sendJson(SCPChannel.COSMETICS_REMOVE, payload);
        });

        setButtonColor(ButtonColor.GRAY_62);
        setSize(new V3(200, 256));
        addChild(text, removeButton);
    }

    @Override
    protected void setupListeners() {
        registerEvent(HoverEvent.class, event -> {
            Animation.stop(this.genericThis, "interactive");
            updateColor();
        });
    }
}
