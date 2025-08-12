package dev.matswuuu.scp.game.map.configuration;

import dev.matswuuu.scp.game.map.WorldObject;
import dev.matswuuu.scp.game.map.configuration.structure.MapStructure;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.springframework.validation.annotation.Validated;

@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class Area {

    Vector pos1;
    Vector pos2;

    public Vector getPos1(MapStructure<?> structure) {
        var pivot = structure.getScheme().getPivot();
        var structurePos = structure.getPos();
        var structureFace = structure.getFace();
        return WorldUtil.rotateXZ(pos1, pivot, structureFace).add(structurePos.clone());
    }

    public Vector getPos2(MapStructure<?> structure) {
        var pivot = structure.getScheme().getPivot();
        var structurePos = structure.getPos();
        var structureFace = structure.getFace();
        return WorldUtil.rotateXZ(pos2, pivot, structureFace).add(structurePos.clone());
    }


}
