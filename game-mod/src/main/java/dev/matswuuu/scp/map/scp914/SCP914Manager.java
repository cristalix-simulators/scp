package dev.matswuuu.scp.map.scp914;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP914Manager implements Manager {

    Map<UUID, SCP914Structure> structureMap = new HashMap<>();

    public SCP914Structure getStructure(UUID id) {
        return structureMap.get(id);
    }

    public void addStructure(UUID id, SCP914Structure structure) {
        structureMap.put(id, structure);
    }

}
