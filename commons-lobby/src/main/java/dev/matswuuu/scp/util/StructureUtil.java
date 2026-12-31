package dev.matswuuu.scp.util;

import lombok.experimental.UtilityClass;
import lombok.val;
import lombok.var;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@UtilityClass
public class StructureUtil {

    public Pos rotateBlock(Pos block, int rotation) {
        val dx = -block.getX();
        val dz = -block.getZ();
        var rx = dx;
        var rz = dz;

        switch (rotation) {
            case 90:
                rx = -dz;
                rz = dx;
                break;
            case 180:
                rx = -dx;
                rz = -dz;
                break;
            case 270:
                rx = dz;
                rz = -dx;
                break;
        }

        return new Pos(rx, block.getY(), rz);
    }

    public Set<Pos> getPreviewBlocks(Collection<Pos> schemeBlocks, Pos pos, int rotation) {
        return schemeBlocks.stream()
                .map(block -> StructureUtil.rotateBlock(block, rotation).add(pos))
                .collect(Collectors.toSet());
    }

    public boolean canPlace(Collection<Pos> placedBlocks,
                            Collection<Pos> structureBlocks) {
        for (val block : structureBlocks) {
            if (placedBlocks.contains(block)) return false;
        }
        return true;
    }

}
