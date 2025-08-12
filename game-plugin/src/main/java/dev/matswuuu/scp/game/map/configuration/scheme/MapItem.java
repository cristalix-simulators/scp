package dev.matswuuu.scp.game.map.configuration.scheme;

import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.plugin.item.configuration.GameItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MapItem extends WorldObject {

    GameItem item;

    public MapItem(Vector pos, GameItem item) {
        super(pos, BlockFace.NORTH);
        this.item = item;
    }

}
