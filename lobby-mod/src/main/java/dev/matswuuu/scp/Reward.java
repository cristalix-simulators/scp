package dev.matswuuu.scp;

import dev.matswuuu.simulators.LootBoxReward;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.item.ItemRender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Reward implements LootBoxReward {

    String id;
    double probability;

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
        return new ItemRender()
                .setItem(ItemStack.of(Items.CLAY_BALL, 0, 1));
    }

}
