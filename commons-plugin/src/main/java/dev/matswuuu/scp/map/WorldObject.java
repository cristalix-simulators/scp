package dev.matswuuu.scp.map;

import dev.matswuuu.scp.map.structure.MapStructure;
import dev.matswuuu.scp.util.WorldUtil;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class WorldObject implements Directional {

    @NotNull
    Vector pos;
    @NotNull
    BlockFace face;

    @Override
    public int getRotation(MapStructure<?> structure) {
        return WorldUtil.degrees360(getYaw() + structure.getYaw());
    }

    @Override
    public float getYaw() {
        return WorldUtil.getYaw(face);
    }

    @Override
    public Vector getRotatedPos(Vector pivot, BlockFace face) {
        return WorldUtil.rotateXZ(pos, pivot, face);
    }

}
