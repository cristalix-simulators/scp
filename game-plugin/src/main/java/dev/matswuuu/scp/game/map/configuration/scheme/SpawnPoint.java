package dev.matswuuu.scp.game.map.configuration.scheme;

import dev.matswuuu.scp.game.map.WorldObject;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

public class SpawnPoint extends WorldObject {

    public SpawnPoint(Vector pos, BlockFace face) {
        super(pos, face);
    }

}
