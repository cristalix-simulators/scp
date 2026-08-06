package dev.matswuuu.sprukkit.util.boundingbox;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.Collection;

public interface BoundingBox extends Cloneable {

    World getWorld();

    boolean contains(Location location);

    boolean contains(Block block);

    Collection<Location> getLocations();

    Collection<Block> getBlocks();

}
