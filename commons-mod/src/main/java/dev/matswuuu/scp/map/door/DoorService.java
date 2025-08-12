package dev.matswuuu.scp.map.door;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.scp.map.WorldButton;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DoorService implements Manager {

    Multimap<UUID, WorldButton> buttonMap = HashMultimap.create();

    public Collection<WorldButton> getButtons(UUID doorId) {
        return buttonMap.get(doorId);
    }

    public void addDoor(UUID doorId, Collection<WorldButton> buttons) {
        buttonMap.putAll(doorId, buttons);
    }

}
