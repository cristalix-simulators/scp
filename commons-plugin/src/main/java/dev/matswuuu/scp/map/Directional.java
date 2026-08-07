package dev.matswuuu.scp.map;

import dev.matswuuu.scp.map.structure.MapStructure;
import dev.matswuuu.scp.util.HashUtil;
import dev.matswuuu.scp.util.WorldUtil;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

public interface Directional {

    int getRotation(MapStructure<?> structure);

    float getYaw();

    Vector getRotatedPos(Vector pivot, BlockFace face);

    default Location getLocation(MapStructure<?> structure) {
        return getLocation(structure, 0);
    }

    default Location getLocation(MapStructure<?> structure, int extraRotation) {
        var rotation = WorldUtil.normalizeYaw(structure.getRotation() + extraRotation);
        var pivot = structure.getScheme().getPivot();
        var structurePos = structure.getPos();
        var structureFace = WorldUtil.getYawDirection(rotation).getOppositeFace();
        var pos = getRotatedPos(pivot, structureFace).add(structurePos);
        var face = WorldUtil.yawToBlockFace(getYaw() + rotation);
        return WorldUtil.getLocation(structure.getWorld(), pos, face);
    }

    default int getHash(MapStructure<?> structure) {
        var location = getLocation(structure);
        return HashUtil.getHash(location.getBlock());
    }

    default int getHashWithFace(MapStructure<?> structure) {
        var location = getLocation(structure);
        var face = WorldUtil.yawToBlockFace(getYaw() + structure.getYaw());
        return HashUtil.getHash(location.getBlock(), face);
    }
}
