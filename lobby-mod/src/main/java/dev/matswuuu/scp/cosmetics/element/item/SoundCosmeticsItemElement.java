package dev.matswuuu.scp.cosmetics.element.item;

import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.Currency;
import dev.matswuuu.scp.cosmetics.configuration.SoundProperties;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.V3;

import java.util.Map;

public class SoundCosmeticsItemElement extends CosmeticsItemElement<SoundProperties> {

    public SoundCosmeticsItemElement(Map<String, Currency> currencyMap,
                                     CosmeticsItem item,
                                     CosmeticsProperties properties) {
        super(currencyMap, item, properties);
    }

    @Override
    protected AbstractElement<?> getDisplay(SoundProperties properties) {
        return new Text("\uE437")
                .setScale(4)
                .setPos(new V3(8, 70));
    }

}
