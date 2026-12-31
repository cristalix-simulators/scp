package dev.matswuuu.scp.map.scp914.payload;

import lombok.Value;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@Value
public class SCP914RecipeMenuPayload {

    List<RecipeCategory> categories;

    @Value
    public static class RecipeCategory {

        String name;
        List<RecipeEntry> entries;

    }

    @Value
    public static class RecipeEntry {

        ItemStack inputItem;
        List<ItemStack> upgradeOutputs;
        List<ItemStack> downgradeOutputs;

    }

}
