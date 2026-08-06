package dev.matswuuu.scp.util;

import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.*;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_12_R1.CraftServer;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.material.*;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@UtilityClass
public class WorldUtil {

    public World getNMSWorld(org.bukkit.World world) {
        return ((CraftWorld) world).getHandle();
    }

    public World getNMSWorld(Location location) {
        return getNMSWorld(location.getWorld());
    }

    public void disableWorld(String worldName) {
        var craftServer = (CraftServer) Bukkit.getServer();
        var world = craftServer.worlds.remove(worldName);
        if (world != null) {
            var handle = ((CraftWorld) world).getHandle();
            MinecraftServer.SERVER.worlds.remove(handle);
        }
    }

    public void unloadWorld(org.bukkit.World world) throws IOException {
        var file = world.getWorldFolder();
        if (!Bukkit.unloadWorld(world, false)) {
            throw new RuntimeException("Error while unloading world: %s".formatted(world.getName()));
        }
        FileUtils.deleteDirectory(file);
    }

    public void unloadWorld(String worldName) throws IOException {
        unloadWorld(Bukkit.getWorld(worldName));
    }

    public boolean worldExists(String worldName) {
        var worldFile = new File(Bukkit.getWorldContainer(), worldName);
        return worldFile.exists();
    }

    public Vector getMin(Vector pos1, Vector pos2) {
        var x = Math.min(pos1.getX(), pos2.getX());
        var y = Math.min(pos1.getY(), pos2.getY());
        var z = Math.min(pos1.getZ(), pos2.getZ());
        return new Vector(x, y, z);
    }

    public Vector getMax(Vector pos1, Vector pos2) {
        var x = Math.max(pos1.getX(), pos2.getX());
        var y = Math.max(pos1.getY(), pos2.getY());
        var z = Math.max(pos1.getZ(), pos2.getZ());
        return new Vector(x, y, z);
    }

    public Location getMin(Location loc1, Location loc2) {
        var min = getMin(loc1.toVector(), loc2.toVector());
        return getLocation(loc1.getWorld(), min);
    }

    public Location getMax(Location loc1, Location loc2) {
        var min = getMax(loc1.toVector(), loc2.toVector());
        return getLocation(loc1.getWorld(), min);
    }

    public Location getLocation(org.bukkit.World world, Vector vector) {
        return new Location(world, vector.getX(), vector.getY(), vector.getZ());
    }

    public Location getLocation(org.bukkit.World world, Vector vector, BlockFace blockFace) {
        var yaw = getYaw(blockFace);
        var pitch = getPitch(blockFace);
        return new Location(world, vector.getX(), vector.getY(), vector.getZ(), yaw, pitch);
    }

    public Location setYawAndPitch(Location location, BlockFace blockFace) {
        location.setYaw(getYaw(blockFace));
        location.setPitch(getPitch(blockFace));
        return location;
    }

    public float getYaw(BlockFace blockFace) {
        var direction = getDirection(blockFace);
        return (float) Math.toDegrees(Math.atan2(-direction.getX(), direction.getZ()));
    }

    public float getPitch(BlockFace blockFace) {
        var direction = getDirection(blockFace);
        return (float) Math.toDegrees(-Math.asin(direction.getY()));
    }

    public Vector getDirection(BlockFace face) {
        return switch (face) {
            case SELF -> new Vector(0, 0, 0);
            case NORTH -> new Vector(0, 0, -1);
            case SOUTH -> new Vector(0, 0, 1);
            case EAST -> new Vector(1, 0, 0);
            case WEST -> new Vector(-1, 0, 0);
            case UP -> new Vector(0, 1, 0);
            case DOWN -> new Vector(0, -1, 0);
            case NORTH_EAST -> new Vector(1, 0, -1).normalize();
            case NORTH_WEST -> new Vector(-1, 0, -1).normalize();
            case SOUTH_EAST -> new Vector(1, 0, 1).normalize();
            case SOUTH_WEST -> new Vector(-1, 0, 1).normalize();
            case EAST_NORTH_EAST -> new Vector(2, 0, -1).normalize();
            case EAST_SOUTH_EAST -> new Vector(2, 0, 1).normalize();
            case WEST_NORTH_WEST -> new Vector(-2, 0, -1).normalize();
            case WEST_SOUTH_WEST -> new Vector(-2, 0, 1).normalize();
            case NORTH_NORTH_EAST -> new Vector(1, 0, -2).normalize();
            case NORTH_NORTH_WEST -> new Vector(-1, 0, -2).normalize();
            case SOUTH_SOUTH_EAST -> new Vector(1, 0, 2).normalize();
            case SOUTH_SOUTH_WEST -> new Vector(-1, 0, 2).normalize();
        };
    }

    public int degrees360(float yaw) {
        return (int) ((yaw + 180) % 360);
    }

    public BlockFace getYawDirection(float yaw) {
        yaw = (yaw % 360 + 360) % 360;
        if (yaw >= 315 || yaw < 45) return BlockFace.SOUTH;
        if (yaw < 135) return BlockFace.WEST;
        if (yaw < 225) return BlockFace.NORTH;
        return BlockFace.EAST;
    }

    public static Location rotateYaw(Location loc, float deltaYaw) {
        var newYaw = normalizeYaw(loc.getYaw() + deltaYaw);
        var location = loc.clone();
        location.setYaw(newYaw);
        return location;
    }

    public Vector rotateXZ(Vector original,
                           Vector pivot,
                           BlockFace direction) {
        var relX = original.getX() - pivot.getX();
        var relY = original.getY() - pivot.getY();
        var relZ = original.getZ() - pivot.getZ();

        return switch (direction) {
            case NORTH -> new Vector(relX, relY, relZ);
            case EAST -> new Vector(-relZ, relY, relX);
            case SOUTH -> new Vector(-relX, relY, -relZ);
            case WEST -> new Vector(relZ, relY, -relX);
            default -> new Vector(relX, relY, relZ);
        };
    }

    public float normalizeYaw(float yaw) {
        if (yaw > 180) yaw -= 360;
        if (yaw < -180) yaw += 360;
        return yaw;
    }

    public BlockFace yawToBlockFace(float yaw) {
        yaw = (yaw % 360 + 360) % 360;

        if (yaw >= 337.5 || yaw < 22.5) return BlockFace.SOUTH;
        else if (yaw < 67.5) return BlockFace.SOUTH_WEST;
        else if (yaw < 112.5) return BlockFace.WEST;
        else if (yaw < 157.5) return BlockFace.NORTH_WEST;
        else if (yaw < 202.5) return BlockFace.NORTH;
        else if (yaw < 247.5) return BlockFace.NORTH_EAST;
        else if (yaw < 292.5) return BlockFace.EAST;
        else return BlockFace.SOUTH_EAST;
    }

    private void setBlockFast(WorldServer world, int x, int y, int z, IBlockData data) {
        if (y < 0 || y >= 256) return;

        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        Chunk chunk = world.getChunkAt(chunkX, chunkZ);

        int sectionY = y >> 4;
        if (sectionY >= chunk.getSections().length) return;

        ChunkSection section = chunk.getSections()[sectionY];
        if (section == null) {
            section = new ChunkSection(sectionY << 4, true);
            chunk.getSections()[sectionY] = section;
        }

        section.setType(x & 15, y & 15, z & 15, data);
    }

    @SuppressWarnings("deprecation")
    public void copyBlock(Block sourceBlock, Block targetBlock, BlockFace rotation) {
        var sourceState = sourceBlock.getState();
        var sourceData = sourceState.getData();
        var targetState = targetBlock.getState();
        targetState.setType(sourceBlock.getType());
        targetState.setData(sourceData.clone());
        targetState.getData().setData(sourceData.getData());
        targetBlock.setData(sourceBlock.getData());

        var targetData = targetState.getData();
        if (targetData instanceof Directional directional) {
            var face = switch (directional.getFacing()) {
                case UP -> BlockFace.UP;
                case DOWN -> BlockFace.DOWN;
                default -> yawToBlockFace(getYaw(directional.getFacing()) + getYaw(rotation) - 180);
            };
            directional.setFacingDirection(face);
        }

        if (targetData instanceof Lever lever) {
            lever.setPowered(((Lever) sourceData).isPowered());
        }

        if (targetData instanceof Vine vine) {
            var sourceVine = (Vine) sourceData;
            for (var blockFace : Vine.possibleFaces) {
                var face = yawToBlockFace(getYaw(blockFace) + getYaw(rotation) - 180);
                if (sourceVine.isOnFace(blockFace)) {
                    vine.putOnFace(face);
                } else {
                    // Remove because we directly copied data
                    vine.removeFromFace(face);
                }
            }
        }

        targetState.update(true);
    }

    public List<Block> copyBlocks(@NotNull Location sourceLoc1,
                                  @NotNull Location sourceLoc2,
                                  @NotNull Location sourcePivot,
                                  @NotNull Location targetLoc) {
        var sourceWorld = sourceLoc1.getWorld();

        if (!sourceWorld.equals(sourceLoc2.getWorld()) || !sourceWorld.equals(sourcePivot.getWorld())) {
            throw new IllegalArgumentException("All source locations must be in the same world.");
        }

        var minX = Math.min(sourceLoc1.getBlockX(), sourceLoc2.getBlockX());
        var minY = Math.min(sourceLoc1.getBlockY(), sourceLoc2.getBlockY());
        var minZ = Math.min(sourceLoc1.getBlockZ(), sourceLoc2.getBlockZ());

        var maxX = Math.max(sourceLoc1.getBlockX(), sourceLoc2.getBlockX());
        var maxY = Math.max(sourceLoc1.getBlockY(), sourceLoc2.getBlockY());
        var maxZ = Math.max(sourceLoc1.getBlockZ(), sourceLoc2.getBlockZ());

        var direction = getYawDirection(targetLoc.getYaw());
        var targetOrigin = targetLoc.toVector();
        var pivot = sourcePivot.toVector();

        var placedBlocks = new ArrayList<Block>();
        for (var x = minX; x <= maxX; x++) {
            for (var y = minY; y <= maxY; y++) {
                for (var z = minZ; z <= maxZ; z++) {
                    var sourceBlock = sourceWorld.getBlockAt(x, y, z);

                    var relative = new Vector(x, y, z);
                    var f = targetLoc.clone().add(rotateXZ(relative, pivot, direction));

                    var targetBlock = f.getBlock();
                    copyBlock(sourceBlock, targetBlock, direction);

                    placedBlocks.add(targetBlock);
                }
            }
        }

//        int sizeX = maxX - minX + 1;
//        int sizeY = maxY - minY + 1;
//        int sizeZ = maxZ - minZ + 1;
//        IBlockData[][][] data = new IBlockData[sizeX][sizeY][sizeZ];
//
//        var bukkitWorld = targetLoc.getWorld();
//        var world = ((CraftWorld) bukkitWorld).getHandle();
//        for (int x = 0; x < sizeX; x++)
//            for (int y = 0; y < sizeY; y++)
//                for (int z = 0; z < sizeZ; z++)
//                    data[x][y][z] = world.getType(new BlockPosition(minX + x, minY + y, minZ + z));
//
//        for (int x = 0; x < sizeX; x++) {
//            for (int y = 0; y < sizeY; y++) {
//                for (int z = 0; z < sizeZ; z++) {
//                    IBlockData blockData = data[x][y][z];
//                    if (blockData.getMaterial() == Material.AIR) continue;
//
//                    Vector rel = new Vector(minX + x, minY + y, minZ + z);
//                    Vector rotated = rotateXZ(rel, pivot, direction);
//                    Vector dest = targetOrigin.clone().add(rotated);
//
//                    int tx = dest.getBlockX();
//                    int ty = dest.getBlockY();
//                    int tz = dest.getBlockZ();
//
//                    setBlockFast(world, tx, ty, tz, blockData);
//                    placedBlocks.add(bukkitWorld.getBlockAt(tx, ty, tz));
//                }
//            }
//        }

//        var dirty = new HashSet<>();
//        for (var b : placedBlocks) {
//            dirty.add(b.getChunk());
//        }
//        for (var chunk : dirty) {
//            ((CraftChunk) chunk).getHandle().a(true);
//        }

        return placedBlocks;
    }

    @SuppressWarnings("unchecked")
    public <T extends Entity> Set<T> getEntitiesInArea(org.bukkit.World world,
                                                       Vector pos1, Vector pos2,
                                                       Predicate<Entity> predicate) {
        var min = getMin(pos1, pos2);
        var max = getMax(pos1, pos2);
        var entities = new HashSet<T>();
        for (var entity : world.getEntities()) {
            var entityPos = entity.getLocation().toVector();
            if (!entityPos.isInAABB(min, max)) continue;
            if (!predicate.test(entity)) continue;

            entities.add((T) entity);
        }
        return entities;
    }

    public <T extends Entity> Set<T> getEntitiesInArea(org.bukkit.World world,
                                                       Vector pos1, Vector pos2) {
        return getEntitiesInArea(world, pos1, pos2, _ -> true);
    }

    public Set<Player> getPlayersInArea(Location loc1, Location loc2) {
        var min = getMin(loc1, loc2).toVector();
        var max = getMax(loc1, loc2).toVector();
        var world = loc1.getWorld();
        return world.getPlayers().stream()
                .filter(player -> player.getLocation().toVector().isInAABB(min, max))
                .collect(Collectors.toSet());
    }

    public boolean isPointInTriangle(Vector p, Vector a, Vector b, Vector c) {
        // Compute normal of the triangle
        var v0 = c.clone().subtract(a);
        var v1 = b.clone().subtract(a);
        var v2 = p.clone().subtract(a);

        // Normal of the triangle plane
        var normal = v0.clone().crossProduct(v1);
        var area = normal.length();

        if (area == 0) return false; // Degenerate triangle

        // Compute barycentric coordinates
        var dot00 = v0.dot(v0);
        var dot01 = v0.dot(v1);
        var dot02 = v0.dot(v2);
        var dot11 = v1.dot(v1);
        var dot12 = v1.dot(v2);

        var denom = (dot00 * dot11 - dot01 * dot01);
        if (denom == 0) return false;

        var u = (dot11 * dot02 - dot01 * dot12) / denom;
        var v = (dot00 * dot12 - dot01 * dot02) / denom;

        // Check if point is inside triangle
        return (u >= 0) && (v >= 0) && (u + v <= 1);
    }

    public List<Block> getTriangleBlocks(Location p1, Location p2, Location p3) {
        var world = p1.getWorld();

        var v1 = p1.toVector();
        var v2 = p2.toVector();
        var v3 = p3.toVector();

        var minX = Math.min(p1.getBlockX(), Math.min(p2.getBlockX(), p3.getBlockX()));
        var maxX = Math.max(p1.getBlockX(), Math.max(p2.getBlockX(), p3.getBlockX()));
        var minY = Math.min(p1.getBlockY(), Math.min(p2.getBlockY(), p3.getBlockY()));
        var maxY = Math.max(p1.getBlockY(), Math.max(p2.getBlockY(), p3.getBlockY()));
        var minZ = Math.min(p1.getBlockZ(), Math.min(p2.getBlockZ(), p3.getBlockZ()));
        var maxZ = Math.max(p1.getBlockZ(), Math.max(p2.getBlockZ(), p3.getBlockZ()));

        var blocks = new ArrayList<Block>();
        for (var x = minX; x <= maxX; x++) {
            for (var z = minZ; z <= maxZ; z++) {
                if (isPointInTriangle(new Vector(x + 0.5, 0, z + 0.5), v1, v2, v3)) {
                    for (var y = minY; y <= maxY; y++) {
                        var block = world.getBlockAt(x, y, z);
                        blocks.add(block);
                    }
                }
            }
        }

        return blocks;
    }

    public Vector rotate(float yaw, double offset) {
        var radians = Math.toRadians(yaw % 360);
        var sideOffsetX = 0.5 - Math.cos(radians) * offset;
        var sideOffsetZ = 0.5 - Math.sin(radians) * offset;
        return new Vector(sideOffsetX, 0, sideOffsetZ);
    }

}
