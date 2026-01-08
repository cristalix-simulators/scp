package dev.matswuuu.scp.plugin.map.structure.door;

import dev.matswuuu.scp.plugin.map.annotation.MetadataValue;
import dev.matswuuu.scp.plugin.map.scheme.door.ElevatorScheme;
import dev.matswuuu.sprukkit.util.WorldUtil;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import org.bukkit.util.Vector;

@Jacksonized
@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ElevatorStructure extends AbstractDoorStructure<ElevatorScheme> {

    @MetadataValue
    final String linkId;
    @MetadataValue
    final int floor;

    // Cache data
    Location platformLoc1;
    Location platformLoc2;

    Location areaMin;
    Location areaMax;

    @Override
    public void init() {
        super.init();

        var pivot = scheme.getPivot();
        var face = getFace();
        var pos1 = WorldUtil.rotateXZ(scheme.getPlatformPos1(), pivot, face);
        var pos2 = WorldUtil.rotateXZ(scheme.getPlatformPos2(), pivot, face);
        platformLoc1 = WorldUtil.getLocation(getWorld(), pos1).add(pos);
        platformLoc2 = WorldUtil.getLocation(getWorld(), pos2).add(pos);

        var vec1 = platformLoc1.toVector();
        var vec2 = platformLoc2.clone().add(0, 5, 0).toVector();
        var min = WorldUtil.getMin(vec1, vec2).subtract(new Vector(1, 1, 1));
        var max = WorldUtil.getMax(vec1, vec2).add(new Vector(1, 1, 1));
        areaMin = WorldUtil.getLocation(getWorld(), min);
        areaMax = WorldUtil.getLocation(getWorld(), max);
    }

    @Override
    public IntSet getHashes() {
        var callButton = scheme.getCallButton();
        var controlButton = scheme.getControlButton();
        return IntOpenHashSet.of(
                callButton.getHashWithFace(this),
                controlButton.getHashWithFace(this)
        );
    }

}
