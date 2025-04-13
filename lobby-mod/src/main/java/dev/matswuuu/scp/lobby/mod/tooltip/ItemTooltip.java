package dev.matswuuu.scp.lobby.mod.tooltip;

import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.xdark.clientapi.item.ItemStack;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.renderer.tooltip.AbstractTooltip;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.C7xColor;
import ru.cristalix.enginex.util.color.MinecraftColor;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ItemTooltip extends AbstractTooltip<CarvedRectangle> {

    public ItemTooltip() {
        super(new CarvedRectangle());
    }

    @Override
    public void updateTooltipPosition(V3 renderPos) {
        val overlay = PostOverlay.get();

        element.setScale(0.74);
        element.setPos(renderPos.multiply(2).add(element.getScale().multiply(new V3(24, -24))));

        var pos = element.getPos();
        val size = element.getSize().multiply(element.getScale());

        if (pos.getX() + size.getX() + 8 > overlay.getSize().getX()) {
            pos = pos.subtract(size.getX() + 48 * element.getScale().getX(), 0, 0);
        }

        val maxPos = overlay.getSize().subtract(size).subtract(8, 8, 0);
        element.setPosX(Math.max(Math.min(pos.getX(), maxPos.getX()), 8))
                .setPosY(Math.max(Math.min(pos.getY(), maxPos.getY()), 8))
                .setEnabled(true);
    }

    public void setItemStack(ItemStack itemStack) {
        element.clearChilds();

        val nameText = new Text(itemStack.getDisplayName())
                .setUpperCase(true)
                .setBold(true)
                .setScale(1.24)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val nameCarved = new CarvedRectangle()
                .setColor(Palette.GREY_MIDDLE)
                .setCarveCorners(true, true, false, false)
                .addChild(nameText);

        val nbt = itemStack.getTagCompound();
        List<String> lore = new ArrayList<>();
        if (nbt.hasKey("display") && nbt.getCompound("display").hasKey("Lore")) {
            val loreTag = nbt.getCompound("display").getList("Lore", 8);
            lore = IntStream.range(0, loreTag.size())
                    .mapToObj(loreTag::getString)
                    .collect(Collectors.toList());
        }

        val itemName = nbt.hasKey("scp") ? nbt.getString("scp") : "";
        val description = String.format(I18nPattern.ITEM_DESCRIPTION, itemName);

        val hasCharacteristics = !lore.isEmpty();
        val characteristicsLayout = new VerticalLayout(8)
                .setEnabled(hasCharacteristics);
        for (val characteristic : lore) {
            val text = new Text(characteristic).setScale(1.16);
            characteristicsLayout.addChild(text);
        }

        val hasDescription = !description.isEmpty();
        val descriptionText = new Text(description)
                .setAutoSkip(290)
                .setColor(MinecraftColor.MINECRAFT_7);
        if (hasCharacteristics) descriptionText.setPos(new V3(0, 8));

        val layout = new VerticalLayout(8)
                .setPos(new V3(14, 58))
                .addChild(characteristicsLayout);
        if (hasDescription) layout.addChild(descriptionText);

        element.setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(nameCarved, layout);

        var x = (nameText.getSize().getX() + 14) * 1.24;
        x = Math.max((layout.getSize().getX() + 14) * 1.16, x);
        x += 14;

        descriptionText.setAutoSkip(x - 28);
        nameCarved.setSize(new V3(x, 48));
        element.setSize(new V3(x, 48 + 10 + layout.getSize().getY() +
                (hasDescription ? 8 : 0) +
                (hasCharacteristics ? 14 : 0)));
    }

}
