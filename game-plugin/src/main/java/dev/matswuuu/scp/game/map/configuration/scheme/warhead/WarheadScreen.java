package dev.matswuuu.scp.game.map.configuration.scheme.warhead;

import dev.matswuuu.scp.game.map.WorldObject;
import lombok.EqualsAndHashCode;
import lombok.Value;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

public class WarheadScreen extends WorldObject {

    public WarheadScreen(Vector pos, BlockFace face) {
        super(pos, face);
    }

}
