package dev.matswuuu.scp.game.map.configuration.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.scp.game.map.configuration.scheme.GameScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.MapScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.game.util.HashUtil;
import dev.matswuuu.scp.plugin.map.GameMapData;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Value
public class GameMap {

    @JsonIgnore
    Int2ObjectMap<MapStructure<?>> structureMap = new Int2ObjectOpenHashMap<>();

    @NotNull
    GameMapData data;
    @NotEmpty
    List<MapLayer> layers;
    @NotNull
    Map<String, Integer> containers = Map.of(
            "scp-500", 3,
            "scp-207", 3,
            "scp-268", 1
    );

    // Cache
    @JsonIgnore
    @Setter
    @NonFinal
    GameScheme scheme;
    @JsonIgnore
    @NonFinal
    Multimap<String, Location> spawnLocations;

    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends MapStructure<?>> T getStructure(int hash) {
        return (T) structureMap.get(hash);
    }

    @Nullable
    public <T extends MapStructure<?>> T getStructure(Block block, BlockFace face) {
        var hash = HashUtil.getHash(block, face);
        return getStructure(hash);
    }

    @Nullable
    public <T extends MapStructure<?>> T getStructure(Block block) {
        var hash = HashUtil.getHash(block);
        return getStructure(hash);
    }

    public ObjectCollection<MapStructure<?>> getStructures() {
        return structureMap.values();
    }

    @SuppressWarnings("unchecked")
    public <S extends MapScheme, T extends MapStructure<S>> Set<T> getStructures(Predicate<MapStructure<?>> filter) {
        return getStructures().stream()
                .filter(filter)
                .map(structure -> (T) structure)
                .collect(Collectors.toSet());
    }

    public <S extends MapScheme, T extends MapStructure<S>> Set<T> getStructures(Class<T> type) {
        return getStructures(v -> v.getClass() == type);
    }

    public Multimap<String, Location> getSpawnLocations() {
        if (spawnLocations != null) return spawnLocations;

        spawnLocations = ArrayListMultimap.create();
        for (var structure : getStructures()) {
            var scheme = structure.getScheme();
            for (var e : scheme.getSpawnPoints().entrySet()) {
                var roleName = e.getKey();
                for (var point : e.getValue()) {
                    spawnLocations.put(roleName, point.getLocation(structure));
                }
            }
        }
        return spawnLocations;
    }

}
