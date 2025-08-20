package dev.matswuuu.scp.cosmetics.element.item;

import dev.matswuuu.scp.cosmetics.configuration.AuraProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.Currency;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.math.V3;
import lombok.val;

import java.util.Map;

public class AuraCosmeticsItemElement extends CosmeticsItemElement<AuraProperties> {

    public AuraCosmeticsItemElement(Map<String, Currency> currencyMap,
                                    CosmeticsItem item,
                                    CosmeticsProperties properties) {
        super(currencyMap, item, properties);
    }

    @Override
    protected AbstractElement<?> getDisplay(AuraProperties properties) {
        val image = new Image()
                .setSize(new V3(128, 128))
                .setPos(new V3(0, 28));
        ImageUtil.setTexture(image, properties.getImagePath());
        return image;
    }

}
