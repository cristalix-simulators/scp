package dev.matswuuu.scp.map.item;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.item.payload.OpenMapItemMenuPayload;
import dev.matswuuu.scp.tooltip.ItemTooltip;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.ItemTool;
import dev.xdark.clientapi.nbt.NBTTagString;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;

public class MapItemElement extends HorizontalLayout {

    public static final V3 SIZE = new V3(14 + 64 + 14 + 300 + 14, 14 + 64 + 14);

    public MapItemElement(OpenMapItemMenuPayload.MapItem data) {
        ItemStack itemStack = data.getItemStack();
        ItemRender itemRender = new ItemRender(itemStack)
                .setSize(new V3(64, 64))
                .setInteractive(true);
        itemRender.registerEvent(PreRenderEvent.class, event -> {
            if (itemRender.isHover()) {
                ItemTooltip.update(itemStack);
            }
        });

        String scheme = I18nPattern.getSchemeName(data.getSchemeId());
        String zone = String.format(I18nPattern.ZONE_NAME, data.getZone());

        Text text = new Text(
                I18n.of(SCPi18n.SCP_GAME_ITEM_SPAWN_AMOUNT, itemStack.getDisplayName(), data.getAmount()),
                I18n.of(SCPi18n.SCP_GAME_ITEM_SPAWN_LOCATION, scheme, zone),
                I18n.of(SCPi18n.SCP_GAME_ITEM_SPAWN_PROBABILITY, (int) (data.getProbability() * 100))
        );
        text.setAutoSkip(300);

        double textY = text.getLines().length * 16 + (text.getLines().length - 1) * 8;
        Container infoContainer = new Container()
                .setSize(new V3(300, textY))
                .addChild(text);

        setInset(14);
        setSpacing(14);
        setColor(Palette.GRAY_DARK_62);
        addChild(itemRender, infoContainer);
    }

}
