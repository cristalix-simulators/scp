package dev.matswuuu.scp.plugin.map.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.scp.plugin.map.scheme.GameScheme;
import dev.matswuuu.scp.plugin.map.scheme.MapScheme;
import dev.matswuuu.scp.plugin.map.GameMapData;
import dev.matswuuu.scp.plugin.util.HashUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_12_R1.CraftServer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class GameMap {

    @JsonIgnore
    Int2ObjectMap<MapStructure<?>> structureMap = new Int2ObjectOpenHashMap<>();

    @NotNull
    GameMapData data;
    @NotEmpty
    Set<MapStructure<?>> sourceStructures;
    @NotNull
    Map<String, Integer> containers = Map.of(
            "scp-500", 3,
            "scp-207", 3,
            "scp-268", 1
    );

    // Cache
    @JsonIgnore
    GameScheme scheme;
    @JsonIgnore
    Multimap<String, Location> spawnLocations;

    public String getSchemePath() {
        return data.getSchemeData().getPath();
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends MapStructure<?>> T getStructure(String schemeId) {
        return (T) structureMap.values().stream()
                .filter(structure -> structure.getSchemeId().equals(schemeId))
                .findFirst()
                .orElse(null);
    }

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

    @JsonIgnore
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
                    var location = point.getLocation(structure);
                    spawnLocations.put(roleName, location);
                }
            }
        }
        return spawnLocations;
    }

    @Override
    public int hashCode() {
        return Objects.hash(data, sourceStructures, containers, scheme);
    }

}
