package dev.matswuuu.scp.plugin.map.scheme.warhead;

import dev.matswuuu.scp.plugin.map.WorldObject;
import dev.matswuuu.scp.plugin.map.structure.MapStructure;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

public class WarheadScreen extends WorldObject {

    public WarheadScreen(Vector pos, BlockFace face) {
        super(pos, face);
    }

    // Получаем направление текста, умножаем на 0.98, чтобы сдвинуть к блоку
    // (0.02 зазор, чтобы не было проблем с рендером)
    // Получаем сторону (лево/право), умножаем на 0.5, чтобы отцентровать текст
    @Override
    public Location getLocation(MapStructure<?> structure) {
        var location = super.getLocation(structure);
        var yaw = getYaw() + structure.getYaw();
        return location.add(WorldUtil.rotate(yaw + 90, 0.48));
    }

}
