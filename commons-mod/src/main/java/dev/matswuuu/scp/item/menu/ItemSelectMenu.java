package dev.matswuuu.scp.item.menu;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.item.menu.payload.ItemSelectMenuOpenPayload;
import dev.matswuuu.scp.item.menu.payload.ItemSelectPayload;
import dev.matswuuu.scp.tooltip.ItemTooltip;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.message.MessageService;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemSelectMenu extends GuiScreenResize<CarvedRectangle> {

    Map<ItemGroup, List<ItemStack>> itemMap;
    VerticalScrollView<GridLayout> itemScroll;

    public ItemSelectMenu(Map<ItemGroup, List<ItemStack>> itemMap) {
        super(new CarvedRectangle());
        this.itemMap = itemMap;

        val titleText = new Text(SCPi18n.SCP_MENU_ITEM_SELECT_TITLE)
                .setPos(new V3(0, -14))
                .setOrigin(Relative.BOTTOM_LEFT)
                .setAlign(Relative.TOP_LEFT);

        val groupList = itemMap.keySet().stream()
                .sorted(Comparator.comparingInt(Enum::ordinal))
                .collect(Collectors.toList());
        val names = groupList.stream()
                .map(itemGroup -> String.format(I18nPattern.ITEM_GROUP_NAME, itemGroup.name()))
                .toArray(String[]::new);
        val groupDropDown = new DropDownList(names)
                .setColor(Palette.GRAY_DARK);
        groupDropDown.registerEvent(DropDownListSelectEvent.class, event -> select(groupList.get(event.getIndex())));

        itemScroll = new VerticalScrollView<>(GridLayout.class)
                .setSizeX(48 * 9 + 10 * 8)
                .setSizeY(48 * 6 + 10 * 5);
        itemScroll.getLayout()
                .setColumns(9)
                .setSpacing(10);
        itemScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        val layout = new VerticalLayout()
                .setSpacing(14)
                .setPos(new V3(14, 14))
                .addChild(groupDropDown, itemScroll);

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setSize(layout.getSize().add(new V3(28 + 14, 28)))
                .setColor(Palette.GRAY_DARK_62)
                .addChild(titleText, layout);
        select(groupList.get(0));
    }

    public static void init() {
        MessageService.registerListener(
                ItemSelectMenuOpenPayload.class, SCPChannel.ITEM_SELECT_MENU_OPEN,
                payload -> {
                    if (Enginex.getCurrentScreen() != null) return;
                    val itemMap = payload.getItemMap();
                    new ItemSelectMenu(itemMap).open();
                }
        );
    }

    private Button getItemElement(ItemStack itemStack) {
        val itemRender = new ItemRender(itemStack)
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER);

        val button = new Button()
                .setButtonColor(ButtonColor.GRAY_62)
                .setSize(new V3(48, 48))
                .addChild(itemRender);
        button.registerEvent(ButtonLeftActionEvent.class, event -> {
            val name = itemStack.getTagCompound().getString(SCPNBT.NAME);
            MessageService.get().sendJson(SCPChannel.ITEM_SELECT, new ItemSelectPayload(name));
        });
        button.registerEvent(PreRenderEvent.class, event -> {
            if (button.isHover()) {
                ItemTooltip.INSTANCE.setItemStack(itemStack);
                ItemTooltip.INSTANCE.updateTooltipPosition(GLUtils.getMousePos());
            }
        });

        return button;
    }

    private void select(ItemGroup group) {
        val itemStacks = itemMap.get(group);
        itemScroll.clearChildren();
        for (val itemStack : itemStacks) {
            val element = getItemElement(itemStack);
            itemScroll.addChild(element);
        }
    }

}