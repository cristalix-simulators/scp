package dev.matswuuu.scp.plugin.map.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.plugin.map.annotation.MetadataValue;
import dev.matswuuu.scp.plugin.map.scheme.ItemHolderScheme;
import dev.matswuuu.scp.plugin.util.HashUtil;
import gg.cristalix.wada.component.structure.data.Structure;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import org.springframework.validation.annotation.Validated;

@Validated
@Jacksonized
@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemHolderStructure extends MapStructure<ItemHolderScheme> {

    @MetadataValue
    @NotBlank
    final String itemName;

    @MetadataValue
    @Min(1)
    int amount;

    @JsonIgnore
    Structure interactableStructure;

    @Override
    public Location getLocation() {
        return super.getLocation();
    }

    @Override
    public IntSet getHashes() {
        var block = getBlockLocation().getBlock();
        var hash = HashUtil.getHash(block);
        return IntOpenHashSet.of(hash);
    }

    public Location getBlockLocation() {
        return getLocation().clone().add(0.5, 2.5, 0.5);
    }

}
