package dev.matswuuu.sprukkit.util.boundingbox;

import dev.matswuuu.sprukkit.util.BlockUtils;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;
import ru.cristalix.core.build.models.Box;
import ru.cristalix.core.math.V3;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class AxisAlignedBB implements BoundingBox {

    World world;
    double minX;
    double minY;
    double minZ;
    double maxX;
    double maxY;
    double maxZ;

    public AxisAlignedBB() {

    }

    public AxisAlignedBB(World world, double minX, double minY, double minZ,
                         double maxX, double maxY, double maxZ) {
        this.world = world;
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
    }

    public AxisAlignedBB(World world, double[] pos1, double[] pos2) {
        this.world = world;

        var minX = pos1[0];
        var minY = pos1[1];
        var minZ = pos1[2];
        var maxX = pos2[0];
        var maxY = pos2[1];
        var maxZ = pos2[2];
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
    }

    public AxisAlignedBB(World world, V3 min, V3 max) {
        this(world, min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
    }

    public AxisAlignedBB(World world, Box box) {
        this(world, box.getA(), box.getB());
    }

    public AxisAlignedBB(Location min, Location max) {
        this(min.getWorld(), min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
    }

    public AxisAlignedBB(Block min, Block max) {
        this(min.getWorld(), min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
    }

    public AxisAlignedBB(World world, Vector min, Vector max) {
        this(world, min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
    }

    public AxisAlignedBB resize(double x1, double y1, double z1, double x2, double y2, double z2) {
        this.minX = Math.min(x1, x2);
        this.minY = Math.min(y1, y2);
        this.minZ = Math.min(z1, z2);
        this.maxX = Math.max(x1, x2);
        this.maxY = Math.max(y1, y2);
        this.maxZ = Math.max(z1, z2);

        return this;
    }

    public Location getMin() {
        return new Location(world, minX, minY, minZ);
    }

    public Location getMax() {
        return new Location(world, maxX, maxY, maxZ);
    }

    public double getWidthX() {
        return (this.maxX - this.minX);
    }

    public double getWidthZ() {
        return (this.maxZ - this.minZ);
    }

    public double getHeight() {
        return (this.maxY - this.minY);
    }

    public double getVolume() {
        return (this.getHeight() * this.getWidthX() * this.getWidthZ());
    }

    public double getCenterX() {
        return (this.minX + this.getWidthX() * 0.5D);
    }

    public double getCenterY() {
        return (this.minY + this.getHeight() * 0.5D);
    }

    public double getCenterZ() {
        return (this.minZ + this.getWidthZ() * 0.5D);
    }

    public Location getCenter() {
        return new Location(this.world, this.getCenterX(), this.getCenterY(), this.getCenterZ());
    }

    public AxisAlignedBB addMinX(double x) {
        this.minX += x;
        return this;
    }

    public AxisAlignedBB addMinY(double y) {
        this.minY += y;
        return this;
    }

    public AxisAlignedBB addMinZ(double z) {
        this.minZ += z;
        return this;
    }

    public AxisAlignedBB addMaxX(double x) {
        this.maxX += x;
        return this;
    }

    public AxisAlignedBB addMaxY(double y) {
        this.maxY += y;
        return this;
    }

    public AxisAlignedBB addMaxZ(double z) {
        this.maxZ += z;
        return this;
    }

    public AxisAlignedBB expand(double negativeX, double negativeY, double negativeZ,
                                double positiveX, double positiveY, double positiveZ) {
        if (negativeX == 0D && negativeY == 0D && negativeZ == 0D &&
                positiveX == 0D && positiveY == 0D && positiveZ == 0D) {
            return this;
        }
        var newMinX = this.minX - negativeX;
        var newMinY = this.minY - negativeY;
        var newMinZ = this.minZ - negativeZ;
        var newMaxX = this.maxX + positiveX;
        var newMaxY = this.maxY + positiveY;
        var newMaxZ = this.maxZ + positiveZ;

        if (newMinX > newMaxX) {
            var centerX = this.getCenterX();
            if (newMaxX >= centerX) {
                newMinX = newMaxX;
            } else if (newMinX <= centerX) {
                newMaxX = newMinX;
            } else {
                newMinX = centerX;
                newMaxX = centerX;
            }
        }

        if (newMinY > newMaxY) {
            var centerY = this.getCenterY();
            if (newMaxY >= centerY) {
                newMinY = newMaxY;
            } else if (newMinY <= centerY) {
                newMaxY = newMinY;
            } else {
                newMinY = centerY;
                newMaxY = centerY;
            }
        }

        if (newMinZ > newMaxZ) {
            var centerZ = this.getCenterZ();
            if (newMaxZ >= centerZ) {
                newMinZ = newMaxZ;
            } else if (newMinZ <= centerZ) {
                newMaxZ = newMinZ;
            } else {
                newMinZ = centerZ;
                newMaxZ = centerZ;
            }
        }

        return this.resize(newMinX, newMinY, newMinZ, newMaxX, newMaxY, newMaxZ);
    }

    public AxisAlignedBB expand(double x, double y, double z) {
        return this.expand(x, y, z, x, y, z);
    }

    public AxisAlignedBB expand(Location expansion) {
        double x = expansion.getX();
        double y = expansion.getY();
        double z = expansion.getZ();

        return this.expand(x, y, z, x, y, z);
    }

    public AxisAlignedBB expand(double expansion) {
        return this.expand(expansion, expansion, expansion, expansion, expansion, expansion);
    }

    public AxisAlignedBB expand(double dirX, double dirY, double dirZ, double expansion) {
        if (expansion == 0D) return this;
        if (dirX == 0D && dirY == 0D && dirZ == 0D) return this;

        var negativeX = (dirX < 0D ? (-dirX * expansion) : 0D);
        var negativeY = (dirY < 0D ? (-dirY * expansion) : 0D);
        var negativeZ = (dirZ < 0D ? (-dirZ * expansion) : 0D);
        var positiveX = (dirX > 0D ? (dirX * expansion) : 0D);
        var positiveY = (dirY > 0D ? (dirY * expansion) : 0D);
        var positiveZ = (dirZ > 0D ? (dirZ * expansion) : 0D);

        return this.expand(negativeX, negativeY, negativeZ, positiveX, positiveY, positiveZ);
    }

    public AxisAlignedBB expand(Location direction, double expansion) {
        return this.expand(direction.getX(), direction.getY(), direction.getZ(), expansion);
    }

    public AxisAlignedBB expandDirectional(double dirX, double dirY, double dirZ) {
        return this.expand(dirX, dirY, dirZ, 1D);
    }

    public AxisAlignedBB expandDirectional(Location direction) {
        return this.expand(direction.getX(), direction.getY(), direction.getZ(), 1D);
    }

    public AxisAlignedBB union(double posX, double posY, double posZ) {
        var newMinX = Math.min(this.minX, posX);
        var newMinY = Math.min(this.minY, posY);
        var newMinZ = Math.min(this.minZ, posZ);
        var newMaxX = Math.max(this.maxX, posX);
        var newMaxY = Math.max(this.maxY, posY);
        var newMaxZ = Math.max(this.maxZ, posZ);

        if (newMinX == this.minX && newMinY == this.minY && newMinZ == this.minZ &&
                newMaxX == this.maxX && newMaxY == this.maxY && newMaxZ == this.maxZ) {
            return this;
        }

        return this.resize(newMinX, newMinY, newMinZ, newMaxX, newMaxY, newMaxZ);
    }

    public AxisAlignedBB union(Location position) {
        return this.union(position.getX(), position.getY(), position.getZ());
    }

    public AxisAlignedBB union(AxisAlignedBB other) {
        if (this.contains(other)) return this;

        var newMinX = Math.min(this.minX, other.minX);
        var newMinY = Math.min(this.minY, other.minY);
        var newMinZ = Math.min(this.minZ, other.minZ);
        var newMaxX = Math.max(this.maxX, other.maxX);
        var newMaxY = Math.max(this.maxY, other.maxY);
        var newMaxZ = Math.max(this.maxZ, other.maxZ);

        return this.resize(newMinX, newMinY, newMinZ, newMaxX, newMaxY, newMaxZ);
    }

    public AxisAlignedBB intersection(AxisAlignedBB other) {
        var newMinX = Math.max(this.minX, other.minX);
        var newMinY = Math.max(this.minY, other.minY);
        var newMinZ = Math.max(this.minZ, other.minZ);
        var newMaxX = Math.min(this.maxX, other.maxX);
        var newMaxY = Math.min(this.maxY, other.maxY);
        var newMaxZ = Math.min(this.maxZ, other.maxZ);

        return this.resize(newMinX, newMinY, newMinZ, newMaxX, newMaxY, newMaxZ);
    }

    public AxisAlignedBB shift(double shiftX, double shiftY, double shiftZ) {
        if (shiftX == 0D && shiftY == 0D && shiftZ == 0D) return this;
        return this.resize(this.minX + shiftX, this.minY + shiftY, this.minZ + shiftZ,
                this.maxX + shiftX, this.maxY + shiftY, this.maxZ + shiftZ);
    }

    public AxisAlignedBB shift(Location shift) {
        return this.shift(shift.getX(), shift.getY(), shift.getZ());
    }

    private boolean overlaps(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return this.minX < maxX && this.maxX > minX &&
                this.minY < maxY && this.maxY > minY &&
                this.minZ < maxZ && this.maxZ > minZ;
    }

    public boolean overlaps(AxisAlignedBB other) {
        return this.overlaps(other.minX, other.minY, other.minZ, other.maxX, other.maxY, other.maxZ);
    }

    public boolean overlaps(Location min, Location max) {
        var x1 = min.getX();
        var y1 = min.getY();
        var z1 = min.getZ();
        var x2 = max.getX();
        var y2 = max.getY();
        var z2 = max.getZ();

        return this.overlaps(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
                Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2));
    }

    public boolean contains(World world, double x, double y, double z) {
        return (this.world == null || this.world.equals(world)) &&
                x >= this.minX && x <= this.maxX &&
                y >= this.minY && y <= this.maxY &&
                z >= this.minZ && z <= this.maxZ;
    }

    public boolean contains(Block block) {
        return this.contains(block.getWorld(), block.getX(), block.getY(), block.getZ());
    }

    @Override
    public boolean contains(Location location) {
        return this.contains(location.getWorld(), location.getX(), location.getY(), location.getZ());
    }

    private boolean contains(World world, double minX, double minY, double minZ,
                             double maxX, double maxY, double maxZ) {
        return (this.world == null || this.world.equals(world)) &&
                this.minX <= minX && this.maxX >= maxX &&
                this.minY <= minY && this.maxY >= maxY &&
                this.minZ <= minZ && this.maxZ >= maxZ;
    }

    public boolean contains(AxisAlignedBB other) {
        return this.contains(other.getWorld(), other.minX, other.minY, other.minZ,
                other.maxX, other.maxY, other.maxZ);
    }

    public boolean contains(Location min, Location max) {
        var minWorld = min.getWorld();
        var maxWorld = max.getWorld();
        if (!minWorld.equals(maxWorld)) throw new RuntimeException("Locations must have the same world!");
        var x1 = min.getX();
        var y1 = min.getY();
        var z1 = min.getZ();
        var x2 = max.getX();
        var y2 = max.getY();
        var z2 = max.getZ();

        return this.contains(minWorld, Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
                Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2));
    }

    @Override
    public Collection<Location> getLocations() {
        return BlockUtils.getVolume(getMin(), getMax());
    }

    @Override
    public Collection<Block> getBlocks() {
        return getLocations().stream().map(Location::getBlock).toList();
    }

    @Override
    public AxisAlignedBB clone() {
        return new AxisAlignedBB(getMin(), getMax());
    }

}
