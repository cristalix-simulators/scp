package dev.matswuuu.scp.plugin.map;

import dev.matswuuu.scp.plugin.map.structure.MapStructure;
import dev.matswuuu.scp.plugin.util.HashUtil;
import dev.matswuuu.sprukkit.util.WorldUtil;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

public interface Directional {

    int getRotation(MapStructure<?> structure);

    float getYaw();

    Vector getRotatedPos(Vector pivot, BlockFace face);

    default Location getLocation(MapStructure<?> structure) {
        var pivot = structure.getScheme().getPivot();
        var structurePos = structure.getPos();
        var structureFace = structure.getFace();
        var pos = getRotatedPos(pivot, structureFace).add(structurePos);
        var face = WorldUtil.yawToBlockFace(getYaw() + structure.getYaw());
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
