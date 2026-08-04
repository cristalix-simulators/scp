package dev.matswuuu.sprukkit.util.boundingbox;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import ru.cristalix.core.build.models.Cylinder;
import ru.cristalix.core.math.V2;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class CylinderBB implements BoundingBox {

    Location mid;
    double radius;
    double height;

    public CylinderBB(World world, Cylinder cylinder, double height) {
        var v3 = cylinder.getCentre();
        this.mid = new Location(world, v3.getX(), v3.getY(), v3.getZ());
        this.radius = cylinder.getRadius();
        this.height = height;
    }

    public CylinderBB(World world, Cylinder cylinder) {
        this(world, cylinder, 0);
    }

    public CylinderBB addHeight(double height) {
        this.height += height;
        return this;
    }

    public CylinderBB removeHeight(double height) {
        this.height -= height;
        return this;
    }

    @Override
    public World getWorld() {
        return mid.getWorld();
    }

    @Override
    public boolean contains(Location location) {
        var v2Point = new V2(location.getX(), location.getZ());
        var v2Mid = new V2(mid.getX(), mid.getZ());

        return location.getWorld().equals(mid.getWorld()) &&
                location.getY() >= mid.getY() &&
                location.getY() <= mid.getY() + height &&
                v2Point.distanceSquared(v2Mid) <= Math.pow(radius, 2);
    }

    @Override
    public boolean contains(Block block) {
        return contains(block.getLocation());
    }

    @Override
    public Collection<Location> getLocations() {
        return getBlocks().stream().map(Block::getLocation).toList();
    }

    @Override
    public Collection<Block> getBlocks() {
        var blocks = new HashSet<Block>();
        var centerBlock = mid.getBlock();
        var squaredRadius = radius * radius;

        for (var x = -radius; x <= radius; x++) {
            for (var y = -height; y <= height; y++) {
                for (var z = -radius; z <= radius; z++) {
                    var b = centerBlock.getRelative((int) x, (int) y, (int) z);
                    if (centerBlock.getLocation().distanceSquared(b.getLocation()) <= squaredRadius)
                        blocks.add(b);
                }
            }
        }

        return blocks;
    }

    public List<Location> getCornerLocations() {
        var world = mid.getWorld();

        var fullLocations = getLocations();
        var locations = new ArrayList<Location>();
        for (var l : fullLocations) {
            var x = l.getBlockX();
            var y = l.getBlockY();
            var z = l.getBlockZ();

            var front = new Location(world, x + 1, y, z);
            var back = new Location(world, x - 1, y, z);
            var left = new Location(world, x, y, z + 1);
            var right = new Location(world, x, y, z - 1);

            if (!(fullLocations.contains(front) && fullLocations.contains(back) &&
                    fullLocations.contains(left) && fullLocations.contains(right)))
                locations.add(l);
        }

        return locations;
    }

    @Override
    public CylinderBB clone() {
        return new CylinderBB(mid, radius, height);
    }

}
