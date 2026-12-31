package dev.matswuuu.scp.map.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.map.annotation.MetadataValue;
import dev.matswuuu.scp.map.scheme.ItemHolderScheme;
import dev.matswuuu.scp.util.HashUtil;
import gg.cristalix.wada.component.structure.data.Structure;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

@Setter
@Getter
public class ItemHolderStructure extends MapStructure<ItemHolderScheme> {

    @MetadataValue
    @NotBlank
    private String itemName;

    @MetadataValue
    @Min(1)
    private int amount;

    @JsonIgnore
    private Structure interactableStructure;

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
