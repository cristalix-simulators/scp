package dev.matswuuu.scp.cosmetics.element.item;

import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.Currency;
import dev.matswuuu.scp.cosmetics.configuration.TagProperties;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.V3;

import java.util.Map;

public class TagCosmeticsItemElement extends CosmeticsItemElement<TagProperties> {

    public TagCosmeticsItemElement(Map<String, Currency> currencyMap,
                                   CosmeticsItem item,
                                   CosmeticsProperties properties) {
        super(currencyMap, item, properties);
    }

    @Override
    protected AbstractElement<?> getDisplay(TagProperties properties) {
        return new Text(properties.getEmoji())
                .setScale(4)
                .setPos(new V3(8, 70));
    }

}
