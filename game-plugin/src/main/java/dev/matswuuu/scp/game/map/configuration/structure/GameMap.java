package dev.matswuuu.scp.game.map.configuration.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.game.map.configuration.scheme.MapScheme;
import dev.matswuuu.scp.game.map.configuration.scheme.warhead.WarheadActivationScheme;
import dev.matswuuu.scp.game.util.HashUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Value;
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

    @NotBlank
    String schemePath;
    @NotEmpty
    List<MapLayer> layers;
    @NotNull
    Map<String, Integer> containers = Map.of(
            "scp-500", 3,
            "scp-207", 3,
            "scp-268", 1
    );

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

    @SuppressWarnings("unchecked")
    public <S extends MapScheme, T extends MapStructure<S>> Set<T> getStructures(Predicate<MapStructure<?>> filter) {
        return structureMap.values().stream()
                .filter(filter)
                .map(structure -> (T) structure)
                .collect(Collectors.toSet());
    }

    public <S extends MapScheme, T extends MapStructure<S>> Set<T> getStructures(Class<T> type) {
        return getStructures(v -> v.getClass() == type);
    }

}
