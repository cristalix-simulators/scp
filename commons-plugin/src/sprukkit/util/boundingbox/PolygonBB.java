package dev.matswuuu.sprukkit.util.boundingbox;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import ru.cristalix.core.build.models.Polygon;
import ru.cristalix.core.math.V3;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
@AllArgsConstructor
public class PolygonBB implements BoundingBox {

    World world;
    Polygon polygon;

    @Override
    public boolean contains(Location location) {
        return location.getWorld().equals(world) &&
                polygon.isInZone(new V3(location.getX(), location.getY(), location.getZ()));
    }

    @Override
    public boolean contains(Block block) {
        return contains(block.getLocation());
    }

    @Override
    public Collection<Location> getLocations() {
        throw new UnsupportedOperationException("haven't done yet");
    }

    @Override
    public Collection<Block> getBlocks() {
        return getLocations().stream().map(Location::getBlock).toList();
    }

    @Override
    public PolygonBB clone() {
        return new PolygonBB(world, polygon);
    }

}
