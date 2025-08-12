package dev.matswuuu.scp.game.map;

import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import dev.matswuuu.sprukkit.util.WorldUtil;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;
import org.springframework.validation.annotation.Validated;

@Validated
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
        return WorldUtil.getYaw(face) - 180;
    }

    @Override
    public Vector getRotatedPos(Vector pivot, BlockFace face) {
        return WorldUtil.rotateXZ(pos, pivot, face);
    }

}
