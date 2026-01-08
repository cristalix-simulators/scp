package dev.matswuuu.scp.map.item;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.condition.ConditionService;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.plugin.map.scheme.MapItem;
import dev.matswuuu.scp.plugin.map.structure.GameMap;
import dev.matswuuu.scp.plugin.map.structure.MapStructure;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MapItemService implements GameLifecycle {

    ItemService itemService;
    ConditionService conditionService;

    @Override
    public void preinitialize(GameSCPArena arena) {
        var map = arena.getGameMap();
        for (var structure : map.getStructures()) {
            spawnItems(structure);
        }
    }

    public void spawnItems(MapStructure<?> structure) {
        var scheme = structure.getScheme();
        var face = structure.getFace();
        var pivot = scheme.getPivot();
        var location = structure.getLocation();
        var arena = (GameSCPArena) structure.getArena();

        for (var mapItem : scheme.getItems()) {
            if (!conditionService.match(mapItem, arena)) continue;

            var item = mapItem.getItem();
            var probability = item.getProbability();
            if (RandomUtils.nextDouble(0, 1) > probability) continue;

            var pos = mapItem.getRotatedPos(pivot, face);
            var itemLoc = location.toCenterLocation().add(pos);
            var itemStack = itemService.getItemStack(item.getItemId());
            itemLoc.getWorld().dropItem(itemLoc, itemStack);
        }
    }

}
