package dev.matswuuu.scp.game.map.configuration.structure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.map.annotation.MetadataValue;
import dev.matswuuu.scp.game.map.configuration.scheme.ItemHolderScheme;
import dev.matswuuu.scp.game.map.item.holder.ItemHolderData;
import dev.matswuuu.scp.game.util.HashUtil;
import dev.matswuuu.scp.util.i18n.I18nPattern;
import dev.matswuuu.sprukkit.util.I18n;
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
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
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
    public IntSet getHashes() {
        var block = getBlockLocation().getBlock();
        var hash = HashUtil.getHash(block);
        return IntOpenHashSet.of(hash);
    }

    public Location getBlockLocation() {
        return getLocation().clone().add(0.5, 2.5, 0.5);
    }

}
