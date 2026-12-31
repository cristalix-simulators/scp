package dev.matswuuu.scp.inventory;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.inventory.payload.RoleInventoryOpenPayload;
import dev.matswuuu.scp.tooltip.ItemTooltip;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTPrimitive;
import dev.xdark.clientapi.nbt.NBTTagString;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.i18n.I18n;
import lombok.val;
import lombok.var;

import java.text.DecimalFormat;
import java.util.Map;

public class InventoryMenu extends GuiScreenResize<CarvedRectangle> {

    private static final DecimalFormat FORMAT = new DecimalFormat("#.##");
    private static final int SLOTS = 27;
    private static final int HOTBAR = 9;

    public InventoryMenu(String roleName,
                         Map<Integer, RoleInventoryOpenPayload.InventoryItem> itemMap) {
        super(new CarvedRectangle());

        val titleText = new Text(I18n.of(SCPi18n.SCP_LOBBY_MENU_INVENTORY_TITLE, String.format(I18nPattern.ROLE_NAME, roleName)))
                .setPos(new V3(0, -14))
                .setOrigin(Relative.BOTTOM_LEFT)
                .setAlign(Relative.TOP_LEFT);
        val inventoryLayout = new GridLayout(LayoutPriority.HORIZONTAL, 3, 9)
                .setSpacing(10)
                .setPos(new V3(14, 14));
        val hotbarLayout = new HorizontalLayout()
                .setSpacing(10)
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        for (var i = HOTBAR; i < SLOTS + HOTBAR; i++) {
            val element = getItemElement(i);
            inventoryLayout.addChild(element);
        }
        for (var i = 0; i < HOTBAR; i++) {
            val element = getItemElement(i);
            hotbarLayout.addChild(element);
        }

        setOpenAnimation(true);
        setCloseAnimation(true);
        getRootElement()
                .setSizeX(14 * 2 + 48 * 9 + 10 * (9 - 1))
                .setSizeY(14 * 2 + 48 * 3 + 10 * (3 - 1) + 18 + 48)
                .setColor(Palette.GRAY_DARK_62)
                .addChild(titleText, inventoryLayout, hotbarLayout);

        for (val e : itemMap.entrySet()) {
            val index = e.getKey();
            val item = e.getValue();
            val itemStack = item.getItemStack();
            val itemRender = getElementById("slot-" + index, ItemRender.class);

            val probability = item.getProbability();
            if (probability < 1) {
                val nbt = itemStack.getTagCompound();
                val lore = nbt.getCompound("display").getList("Lore", 8);
                val stringProbability = FORMAT.format(probability * 100);
                lore.add(0, NBTTagString.of(I18n.of(SCPi18n.SCP_LOBBY_MENU_INVENTORY_PROBABILITY, stringProbability)));
            }

            itemRender.setItem(itemStack);
        }
    }

    public static void init() {
        MessageService.registerListener(
                RoleInventoryOpenPayload.class, SCPChannel.ROLE_INVENTORY_OPEN,
                payload -> {
                    val roleName = payload.getRoleName();
                    val itemMap = payload.getItemMap();
                    new InventoryMenu(roleName, itemMap).open();
                }
        );
    }

    private Button getItemElement(int index) {
        val itemRender = new ItemRender()
                .setId("slot-" + index)
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER);
        val button = new Button()
                .setButtonColor(ButtonColor.GRAY_62)
                .setSize(new V3(48, 48))
                .addChild(itemRender);
        button.registerEvent(PreRenderEvent.class, event -> {
            val itemStack = itemRender.getItem();
            if (button.isHover() && itemStack != null) {
                ItemTooltip.INSTANCE.setItemStack(itemStack);
                ItemTooltip.INSTANCE.updateTooltipPosition(GLUtils.getMousePos());
            }
        });

        return button;
    }

}
