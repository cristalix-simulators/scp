package dev.matswuuu.scp.map.item;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.element.AbstractMenu;
import dev.matswuuu.scp.map.item.payload.OpenMapItemMenuPayload;
import dev.matswuuu.scp.util.SCPChannel;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.math.V3;
import lombok.val;

public class MapItemMenu extends AbstractMenu {

    public MapItemMenu(OpenMapItemMenuPayload payload) {
        val x = MapItemElement.SIZE.getX();
        val y = MapItemElement.SIZE.getY();

        val infoText = new Text(SCPi18n.SCP_GAME_ITEM_INFO)
                .setAutoSkip(430);
        val infoContainer = new Container()
                .setSize(new V3(x + 14, infoText.getLines().length * 16 + (infoText.getLines().length - 1) * 8 + 16))
                .addChild(infoText);

        val itemScroll = new VerticalScrollView<VerticalLayout>()
                .setSize(new V3(x, y * 4 + 14 * 3));
        itemScroll.getLayout()
                .setSpacing(14);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        val itemScrollWrapper = new Container()
                .setSize(itemScroll.getSize().add(new V3(14, 0)))
                .addChild(itemScroll);

        for (val mapItem : payload.getItems()) {
            itemScroll.addChild(new MapItemElement(mapItem));
        }

        VerticalLayout layout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(AbstractMenu.BACKGROUND_COLOR)
                .addChild(infoContainer, itemScrollWrapper);

        getRootElement()
                .addChild(layout);
        setHeader(SCPi18n.SCP_GAME_ITEM_TITLE);
    }

    public static void init() {
        MessageService.registerListener(
                OpenMapItemMenuPayload.class, SCPChannel.MAP_ITEM_MENU_OPEN,
                payload -> new MapItemMenu(payload).open()
        );
    }

}
