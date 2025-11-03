package dev.matswuuu.scp.plugin.util;

import lombok.experimental.UtilityClass;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.Objects;

@UtilityClass
public class HashUtil {

    public int getHash(Block block, BlockFace face) {
        var blockKey = block.getBlockKey();
        var world = block.getWorld();
        return Objects.hash(blockKey, face, world.hashCode());
    }

    public int getHash(Block block) {
        return Objects.hash(block.getBlockKey(), block.getWorld());
    }

}
