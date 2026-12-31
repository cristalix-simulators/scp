package dev.matswuuu.scp.util;

import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.math.RayTraceResult;
import dev.xdark.clientapi.math.Vec3d;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.boundingbox.util.BoundingBoxUtil;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class PlayerUtil {

    public V3 getTargetPos(EntityPlayer player, boolean allowMiss) {
        val playerPos = Enginex.getGameSettings().getInterpolatedPlayerPos();
        val eyePos = Vec3d.of(playerPos.getX(), playerPos.getY() + player.getEyeHeight(), playerPos.getZ());
        val endPos = BoundingBoxUtil.getReachEnd(eyePos, player.getLookVec(), 4);
        val blockTrace = Enginex.getWorld().rayTraceBlocks(eyePos, endPos, false, false, true);

        if (blockTrace.getType() == RayTraceResult.Type.BLOCK) {
            val pos = blockTrace.getPos();
            return new V3(pos.getX(), pos.getY(), pos.getZ());
        } else if (allowMiss) {
            return new V3(endPos.getX(), endPos.getY(), endPos.getZ());
        } else {
            return null;
        }
    }

    public V3 getTargetBlock(EntityPlayer player, boolean allowMiss) {
        val pos = getTargetPos(player, allowMiss);
        return new V3((int) pos.getX(), (int) pos.getY(), (int) pos.getZ());
    }

}
