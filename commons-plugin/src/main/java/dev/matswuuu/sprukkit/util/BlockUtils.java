package dev.matswuuu.sprukkit.util;

import lombok.experimental.UtilityClass;
import net.minecraft.server.v1_12_R1.ChunkProviderServer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@UtilityClass
public class BlockUtils {

    public List<Location> getVolume(Location loc1, Location loc2, List<O> order) {
        var x1 = loc1.getBlockX();
        var x2 = loc2.getBlockX();
        var topX = Math.max(x1, x2);
        var botX = Math.min(x1, x2);

        var y1 = loc1.getBlockY();
        var y2 = loc2.getBlockY();
        var topY = Math.max(y1, y2);
        var botY = Math.min(y1, y2);

        var z1 = loc1.getBlockZ();
        var z2 = loc2.getBlockZ();
        var topZ = Math.max(z1, z2);
        var botZ = Math.min(z1, z2);

        var world = loc1.getWorld();
        var volume = new ArrayList<Location>();

        var ranges = Map.of(
                O.X, new int[]{botX, topX},
                O.Y, new int[]{botY, topY},
                O.Z, new int[]{botZ, topZ}
        );

        var axis1 = order.get(0);
        var axis2 = order.get(1);
        var axis3 = order.get(2);

        for (int i = ranges.get(axis1)[0]; i <= ranges.get(axis1)[1]; i++) {
            for (int j = ranges.get(axis2)[0]; j <= ranges.get(axis2)[1]; j++) {
                for (int k = ranges.get(axis3)[0]; k <= ranges.get(axis3)[1]; k++) {
                    int x = 0, y = 0, z = 0;
                    for (O axis : O.values()) {
                        var i1 = axis == axis1 ? i : axis == axis2 ? j : k;
                        switch (axis) {
                            case X -> x = i1;
                            case Y -> y = i1;
                            case Z -> z = i1;
                        }
                    }
                    volume.add(new Location(world, x, y, z));
                }
            }
        }

        return volume;
    }

    public List<Location> getVolume(Location loc1, Location loc2) {
        if (loc1.equals(loc2)) return List.of(loc1.clone());

        var x1 = loc1.getBlockX();
        var x2 = loc2.getBlockX();
        var topX = Math.max(x1, x2);
        var botX = Math.min(x1, x2);

        var y1 = loc1.getBlockY();
        var y2 = loc2.getBlockY();
        var topY = Math.max(y1, y2);
        var botY = Math.min(y1, y2);

        var z1 = loc1.getBlockZ();
        var z2 = loc2.getBlockZ();
        var topZ = Math.max(z1, z2);
        var botZ = Math.min(z1, z2);

        var world = loc1.getWorld();
        var volume = new ArrayList<Location>();
        for (int x = botX; x <= topX; x++) {
            for (int y = botY; y <= topY; y++) {
                for (int z = botZ; z <= topZ; z++) {
                    volume.add(new Location(world, x, y, z));
                }
            }
        }

        return volume;
    }

    public List<Location> getVolume(Location mid, int radius) {
        var world = mid.getWorld();
        var x = mid.getX();
        var y = mid.getY();
        var z = mid.getZ();
        var loc1 = new Location(world, x + radius, y, z + radius);
        var loc2 = new Location(world, x - radius, y, z - radius);
        return getVolume(loc1, loc2);
    }

    public Block getBlock(World world, int x, int y, int z) {
        var worldServer = WorldUtil.getNMSWorld(world);
        var chunkProvider = (ChunkProviderServer) worldServer.getChunkProvider();

        if (chunkProvider.isLoaded(x >> 4, z >> 4)) {
            return world.getBlockAt(x, y, z);
        } else {
            return null;
        }
    }

    public Block getBlock(Location location) {
        return getBlock(
                location.getWorld(),
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );
    }

}
