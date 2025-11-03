package dev.matswuuu.scp.plugin.map.structure.door;

import com.google.common.collect.Lists;
import dev.matswuuu.scp.plugin.map.scheme.door.AbstractDoorScheme;
import dev.matswuuu.scp.plugin.map.structure.MapStructure;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.O;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.List;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractDoorStructure<T extends AbstractDoorScheme> extends MapStructure<T> {

    // Cache data
    Location doorPos1;
    Location doorPos2;
    List<List<Block>> blockPartitions;
    int width;

    @Builder.Default
    DoorState state = DoorState.CLOSED;
    /**
     * Door width / 2
     */
    int progress;

    @Override
    public void init() {
        super.init();

        var pivot = scheme.getPivot();
        var face = getFace();
        var pos1 = WorldUtil.rotateXZ(scheme.getDoorPos1(), pivot, face);
        var pos2 = WorldUtil.rotateXZ(scheme.getDoorPos2(), pivot, face);
        doorPos1 = WorldUtil.getLocation(getWorld(), pos1).add(pos);
        doorPos2 = WorldUtil.getLocation(getWorld(), pos2).add(pos);

        var height = Math.abs(pos1.getBlockY() - pos2.getBlockY()) + 1;
        var blocks = BlockUtils.getVolume(doorPos1, doorPos2, List.of(O.X, O.Z, O.Y)).stream()
                .map(Location::getBlock)
                .toList();
        blockPartitions = Lists.partition(blocks, height);

        width = blockPartitions.size();
    }

}
