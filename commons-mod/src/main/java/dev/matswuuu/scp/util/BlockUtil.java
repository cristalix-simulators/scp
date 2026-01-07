package dev.matswuuu.scp.util;

import dev.xdark.clientapi.block.Block;
import gg.cristalix.enginex.math.V3;
import lombok.experimental.UtilityClass;

import java.util.Arrays;
import java.util.List;

@UtilityClass
public class BlockUtil {

    List<Integer> SOLID_BLOCKS = Arrays.asList(
            1, 2, 3, 4, 5, 7, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24,
            25, 26, 29, 33, 34, 35, 36, 41, 42, 43, 44, 45, 46, 47, 48, 49, 52, 53,
            54, 56, 57, 58, 60, 61, 62, 63, 64, 67, 68, 70, 71, 72, 73, 74, 79, 80,
            81, 82, 84, 85, 86, 87, 88, 89, 91, 92, 95, 96, 97, 98, 99, 100, 101,
            102, 103, 107, 108, 109, 110, 112, 113, 114, 116, 117, 118, 120, 121,
            122, 123, 124, 125, 126, 128, 129, 130, 133, 134, 135, 136, 137, 138,
            139, 145, 146, 147, 148, 151, 152, 153, 154, 155, 156, 158, 159, 170,
            172, 173, 160, 161, 162, 163, 164, 174, 175, 178, 183, 184, 185, 186,
            187, 198, 199, 200, 201, 202, 205, 207, 208, 209, 213, 214, 215, 216,
            217, 218, 219, 220, 221, 222, 223, 224, 225, 226, 227, 228, 229, 230,
            231, 232, 233, 234, 235, 236, 237, 238, 239, 240, 241, 242, 243, 244,
            245, 246, 247, 248, 249, 250, 251, 252
    );

    public boolean isSolid(Block block) {
        return SOLID_BLOCKS.contains(block.getId());
    }

    public V3 v3(double[] pos) {
        return new V3(pos[0], pos[1], pos[2]);
    }

}
