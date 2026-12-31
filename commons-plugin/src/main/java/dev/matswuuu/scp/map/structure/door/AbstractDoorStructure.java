package dev.matswuuu.scp.map.structure.door;

import com.google.common.collect.Lists;
import dev.matswuuu.scp.map.annotation.MetadataValue;
import dev.matswuuu.scp.map.scheme.door.AbstractDoorScheme;
import dev.matswuuu.scp.map.structure.MapStructure;
import dev.matswuuu.scp.util.BlockUtils;
import dev.matswuuu.scp.util.O;
import dev.matswuuu.scp.util.WorldUtil;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.List;

@Setter
@Getter
public abstract class AbstractDoorStructure<T extends AbstractDoorScheme> extends MapStructure<T> {

    // Cache data
    protected Location doorPos1;
    protected Location doorPos2;
    protected List<List<Block>> blockPartitions;
    protected int width;

    protected DoorState state = DoorState.CLOSED;
    /**
     * Door width / 2
     */
    protected int progress;
    /**
     * Time when the pending action should start, 0 if none
     */
    protected long pendingUntil;
    /**
     * State to apply when the pending action starts
     */
    protected DoorState pendingState;
    /**
     * Interaction is blocked until this time
     */
    protected long lockedUntil;

    /**
     * If true, any SCP (except SCP-035) can open this door without a keycard
     */
    @MetadataValue
    private boolean availableForSCP;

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

    public boolean isLocked() {
        return pendingUntil > System.currentTimeMillis()
                || lockedUntil > System.currentTimeMillis();
    }

}
