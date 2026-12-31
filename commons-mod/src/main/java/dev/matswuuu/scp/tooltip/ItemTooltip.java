package dev.matswuuu.scp.tooltip;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.xdark.clientapi.event.render.ItemTooltipRender;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.render.tooltip.hovered.HoveredTooltip;
import gg.cristalix.enginex.render.tooltip.hovered.data.HoveredTooltipData;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.util.TextUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.render.tooltip.AbstractTooltip;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.Rectangle;
import org.lwjgl.input.Keyboard;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemTooltip extends AbstractTooltip<VerticalLayout> {

    private static final V3 MIN_SIZE = new V3(300, 0);
    public static final ItemTooltip INSTANCE = new ItemTooltip();

    Text nameText;
    CarvedRectangle nameCarved;
    VerticalLayout characteristicsLayout;

    AbstractLayout<?> layout;
    Text descriptionText;

    public ItemTooltip() {
        super(new VerticalLayout());

        nameText = new Text()
                .setUpperCase(true)
                .setBold(true)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.GREY_MIDDLE)
                .addChild(nameText);
        characteristicsLayout = new VerticalLayout()
                .setSpacing(8);
        descriptionText = new Text()
                .setColor(MinecraftColor.MINECRAFT_7);

        layout = new VerticalLayout()
                .setSpacing(14)
                .setInset(14)
                .addChild(characteristicsLayout, descriptionText);

        element.setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(nameCarved, layout);
    }

    public static void init() {
        PostOverlay.add(INSTANCE.getElement());

        Enginex.registerEvent(ItemTooltipRender.class, event -> {
            val item = event.getStack();
            val nbt = item.getTagCompound();
            if (nbt == null) return;
            if (!nbt.hasKey(SCPNBT.GAME)) return;

            event.setCancelled(true);
            ItemTooltip.INSTANCE.setItemStack(item);
            ItemTooltip.INSTANCE.updateTooltipPosition(new V3(event.getX(), event.getY()));
        });
    }

    public static void update(ItemStack itemStack) {
        INSTANCE.setItemStack(itemStack);
        INSTANCE.updateTooltipPosition(GLUtils.getMousePos());
    }

    public static List<String> getLore(ItemStack itemStack) {
        val nbt = itemStack.getTagCompound();

        if (nbt.hasKey("display") && nbt.getCompound("display").hasKey("Lore")) {
            val loreTag = nbt.getCompound("display").getList("Lore", 8);
            return IntStream.range(0, loreTag.size())
                    .mapToObj(loreTag::getString)
                    .collect(Collectors.toList());
        } else {
            return new ArrayList<>();
        }
    }

    public void setItemStack(ItemStack itemStack) {
        nameText.setValue(itemStack.getDisplayName());

        val nbt = itemStack.getTagCompound();
        val itemName = nbt.hasKey("scp") ? nbt.getString("scp") : "";
        val description = String.format(I18nPattern.ITEM_DESCRIPTION, itemName);
        val lore = getLore(itemStack);

        characteristicsLayout.clearChildren();
        for (val characteristic : lore) {
            val text = new Text(characteristic);
            characteristicsLayout.addChild(text);
        }
        characteristicsLayout.setEnabled(characteristicsLayout.getChildCount() > 0);

        if (Keyboard.isKeyDown(Keyboard.KEY_LMENU)) {
            descriptionText.setValue(description);
        } else {
            descriptionText.setValue(SCPi18n.SCP_ITEM_LORE_PRESS_ALT_FOR_FULL);
        }

        resize();
    }

    private void resize() {
        descriptionText.setAutoSkip(1);
        var x = Math.max(nameText.getSize().getX(), layout.getSize().getX());
        x = Math.max(x, MIN_SIZE.getX());
        nameCarved.setSize(new V3(x + 28, nameText.getSize().getY() + 28));
        descriptionText.setAutoSkip(x);
    }

}
