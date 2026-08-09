package dev.matswuuu.scp.map.scp914.listener;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.item.config.ItemDefinition;
import dev.matswuuu.scp.item.service.ItemService;
import dev.matswuuu.scp.map.config.SCP914ProductProperties;
import dev.matswuuu.scp.map.scp914.SCP914Manager;
import dev.matswuuu.scp.map.scp914.SCP914Mode;
import dev.matswuuu.scp.map.scp914.payload.SCP914RecipeMenuOpenPayload;
import dev.matswuuu.scp.map.scp914.payload.SCP914RecipeMenuPayload;
import dev.matswuuu.scp.map.scp914.payload.SCP914RecipeMenuPayload.RecipeCategory;
import dev.matswuuu.scp.map.scp914.payload.SCP914RecipeMenuPayload.RecipeEntry;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914RecipeMenuOpenListener implements PayloadListener<SCP914RecipeMenuOpenPayload> {

    SCP914Manager scp914Manager;
    ItemService itemService;
    MessageService messageService;

    @Override
    public String getChannel() {
        return SCPChannel.SCP_914_RECIPE_MENU_OPEN;
    }

    @Override
    public void onMessage(Player player, SCP914RecipeMenuOpenPayload message) {
        var recipes = scp914Manager.getRecipes();
        if (recipes.isEmpty()) return;

        var categories = buildCategories(recipes);
        var payload = new SCP914RecipeMenuPayload(categories);
        messageService.send(player, SCPChannel.SCP_914_RECIPE_MENU_OPEN, payload);
    }

    private List<RecipeCategory> buildCategories(Map<String, Map<SCP914Mode, List<SCP914ProductProperties>>> recipes) {
        Map<ItemGroup, List<RecipeEntry>> groupedEntries = new EnumMap<>(ItemGroup.class);
        for (ItemGroup group : ItemGroup.values()) {
            groupedEntries.put(group, new ArrayList<>());
        }

        var itemDefinitions = itemService.getItemDefinitions();

        for (var recipeEntry : recipes.entrySet()) {
            String inputName = recipeEntry.getKey();
            var modes = recipeEntry.getValue();

            ItemDefinition inputDef = itemDefinitions.get(inputName);
            if (inputDef == null) continue;

            ItemStack inputItem = itemService.getItemStack(inputName);
            List<ItemStack> upgradeOutputs = new ArrayList<>();
            List<ItemStack> downgradeOutputs = new ArrayList<>();

            var upgradeProducts = modes.getOrDefault(SCP914Mode.UPGRADE, Collections.emptyList());
            for (SCP914ProductProperties product : upgradeProducts) {
                ItemStack outputItem = itemService.getItemStack(product.getItemName());
                upgradeOutputs.add(outputItem);
            }

            var downgradeProducts = modes.getOrDefault(SCP914Mode.DOWNGRADE, Collections.emptyList());
            for (SCP914ProductProperties product : downgradeProducts) {
                ItemStack outputItem = itemService.getItemStack(product.getItemName());
                downgradeOutputs.add(outputItem);
            }

            RecipeEntry entry = new RecipeEntry(inputItem, upgradeOutputs, downgradeOutputs);
            ItemGroup group = inputDef.getGroup();
            groupedEntries.getOrDefault(group, groupedEntries.get(ItemGroup.OTHER)).add(entry);
        }

        List<RecipeCategory> categories = new ArrayList<>();
        categories.add(new RecipeCategory(
                "Оружие и гранаты", mergeGroups(groupedEntries, ItemGroup.GUN, ItemGroup.GRENADE)));
        categories.add(new RecipeCategory(
                "Патроны", groupedEntries.get(ItemGroup.BULLET)));
        categories.add(new RecipeCategory(
                "Медикамменты", groupedEntries.get(ItemGroup.CONSUMABLE)));
        categories.add(new RecipeCategory(
                "Карты доступа", groupedEntries.get(ItemGroup.CARD)));

        return categories;
    }

    private List<RecipeEntry> mergeGroups(Map<ItemGroup, List<RecipeEntry>> groupedEntries,
                                           ItemGroup... groups) {
        List<RecipeEntry> merged = new ArrayList<>();
        for (ItemGroup group : groups) {
            merged.addAll(groupedEntries.getOrDefault(group, Collections.emptyList()));
        }
        return merged;
    }

}
