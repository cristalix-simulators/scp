package dev.matswuuu.scp.game.map.configuration.structure;

import dev.matswuuu.scp.game.map.annotation.MetadataValue;
import dev.matswuuu.scp.game.map.configuration.scheme.ContainerScheme;
import dev.matswuuu.scp.game.map.permission.PermissionedObject;
import dev.matswuuu.scp.game.util.HashUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Builder;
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
public class ContainerStructure extends MapStructure<ContainerScheme> implements PermissionedObject {

    @MetadataValue
    @Min(0)
    @Builder.Default // Todo: Require to be loaded from config
    final int accessLevel = 4;

    String itemId;
    ArmorStand containerEntity;
    ArmorStand itemEntity;

    @Override
    public int getAccessLevel() {
        return accessLevel;
    }

    @Override
    public IntSet getHashes() {
        var hash = HashUtil.getHash(getBlock());
        return IntOpenHashSet.of(hash);
    }

    public Block getBlock() {
        var location = getBlockLocation();
        return location.clone().add(0, 1, 0).getBlock();
    }

    public Location getBlockLocation() {
        return getLocation().clone().add(0, 1, 0);
    }

}
