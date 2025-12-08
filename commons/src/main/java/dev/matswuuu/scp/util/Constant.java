package dev.matswuuu.scp.util;

import lombok.experimental.UtilityClass;

import java.util.Arrays;
import java.util.Collection;

@UtilityClass
public class Constant {

    public final Collection<Integer> INTERACTION_DISABLE = Arrays.asList(
            // DOORS
            64, 193, 195, 194, 196, 71, 197,
            // TRAPDOORS
            96, 167, 3110, 3111, 3112, 3113, 3114, 3115, 3116, 3117, 3118, 3359, 3404, 3355, 3356, 3357, 3358
    );
    public final Collection<Integer> BULLET_IGNORE = Arrays.asList(
            0,
            64,  // Wooden Door (Oak)
            193, // Spruce Door
            194, // Birch Door
            195, // Jungle Door
            196, // Acacia Door
            197, // Dark Oak Door
            71,  // Iron Door

            // TRAPDOORS
            96, 167, 3110, 3111, 3112, 3113, 3114, 3115, 3116, 3117, 3118, 3359, 3404, 3355, 3356, 3357, 3358,

            // WALLS
            139, // Cobblestone Wall (Includes Mossy Variant)

            // BARS
            101, // Iron Bars

            // FENCES
            85,  // Oak Fence
            113, // Nether Brick Fence
            188, // Spruce Fence
            189, // Birch Fence
            190, // Jungle Fence
            191, // Acacia Fence
            192, // Dark Oak Fence

            // GATES
            107, // Oak Fence Gate
            183, // Spruce Fence Gate
            184, // Birch Fence Gate
            185, // Jungle Fence Gate
            186, // Acacia Fence Gate
            187, // Dark Oak Fence Gate

            // BARRIER
            166  // Barrier Block
    );

}
