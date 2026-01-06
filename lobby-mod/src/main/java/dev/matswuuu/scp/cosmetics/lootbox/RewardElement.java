package dev.matswuuu.scp.cosmetics.lootbox;

import dev.matswuuu.scp.cosmetics.configuration.AuraProperties;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.configuration.TagProperties;
import dev.matswuuu.simulators.LootBoxReward;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RewardElement implements LootBoxReward {

    String id;
    double probability;
    CosmeticsProperties itemProperties;

    @Override
    public String getId() {
        return id;
    }

    @Override
    public double getProbability() {
        return probability;
    }

    @Override
    public AbstractElement<?> getDisplayElement() {
        if (itemProperties instanceof TagProperties) {
            val tag = (TagProperties) itemProperties;
            val emoji = tag.getEmoji();
            return new Text(emoji)
                    .setScale(2.5)
                    .setPosX(emoji.length() == 1 ? 4 : 6);
        } else if (itemProperties instanceof AuraProperties) {
            val aura = (AuraProperties) itemProperties;
            val image = new Image();
            ImageUtil.setTexture(image, aura.getImagePath());
            return image;
        }

        throw new IllegalStateException("Unknown cosmetics type: " + itemProperties.getClass().getName());
    }

}
