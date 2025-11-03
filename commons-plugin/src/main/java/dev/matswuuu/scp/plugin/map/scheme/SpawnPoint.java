package dev.matswuuu.scp.plugin.map.scheme;

import dev.matswuuu.scp.plugin.map.WorldObject;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

public class SpawnPoint extends WorldObject {

    public SpawnPoint(Vector pos, BlockFace face) {
        super(pos, face);
    }

}
