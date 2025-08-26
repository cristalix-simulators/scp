package dev.matswuuu.scp.game.map.item.listener;

import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import dev.matswuuu.scp.game.map.item.MapItemService;
import dev.matswuuu.scp.game.role.reborn.event.RebornEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RebornMapItemEventListener implements BukkitEventListener<RebornEvent> {

    MapItemService mapItemService;

    @Override
    public void onEvent(RebornEvent event) {
        var arena = event.getArena();
        for (var structure : arena.getGameMap().getStructures()) {
            mapItemService.spawnItems(structure);
        }
    }

}
