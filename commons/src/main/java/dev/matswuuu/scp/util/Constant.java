package dev.matswuuu.scp.util;

import lombok.experimental.UtilityClass;

import java.util.Arrays;
import java.util.Collection;

@UtilityClass
public class Constant {

    public final Collection<Integer> INTERACTION_DISABLE = Arrays.asList(
            // DOORS
            64, 193, 195, 194, 196, 71, 197,
//            324, 427, 428, 429, 430, 431, 330, 3310, 3317, 3313, 3315, 3314, 3413, 3316, 3309, 3312, 3311,
            // TRAPDOORS
            96, 167, 3110, 3111, 3112, 3113, 3114, 3115, 3116, 3117, 3118, 3359, 3404, 3355, 3356, 3357, 3358,
            // GATES
            107, 183, 184, 185, 186, 187, 3415, 3454, 3326, 3327, 3494, 3444, 3504, 3328, 3464, 3324, 3325, 3474, 3484,
            // BUTTONS
            77, 143, 3299, 3307, 3304, 3306, 3305, 3300, 3303, 3472, 3502, 3301, 3308, 3412, 3482, 3492, 3298, 3462, 3302, 3442, 3452,
            // LEVER
            69,
            // FLOWER POT
            140
    );
    public final Collection<Integer> BULLET_IGNORE = Arrays.asList(
            0,
            64, 193, 195, 194, 196, 71, 197,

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
            107, 183, 184, 185, 186, 187, 3415, 3454, 3326, 3327, 3494, 3444, 3504, 3328, 3464, 3324, 3325, 3474, 3484,

            // BARRIER
            166  // Barrier Block
    );

}
