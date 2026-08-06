package dev.matswuuu.scp.map.structure;

import dev.matswuuu.scp.map.PermissionedObject;
import dev.matswuuu.scp.map.annotation.MetadataValue;
import dev.matswuuu.scp.map.scheme.ContainerScheme;
import dev.matswuuu.scp.util.HashUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;

@Setter
@Getter
public class ContainerStructure extends MapStructure<ContainerScheme> implements PermissionedObject {

    @MetadataValue
    @Min(0)
    private int accessLevel = 4; // Todo: Require to be loaded from config

    private String itemId;
    private ArmorStand containerEntity;
    private ArmorStand itemEntity;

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
