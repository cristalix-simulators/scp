package dev.matswuuu.scp.map;

import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.math.V3;
import lombok.val;
import lombok.var;

public interface WorldObject {

    static V3 rotateAroundPivot(V3 pos, V3 pivot, int angle) {
        val radians = Math.toRadians(angle * -1);
        val cos = Math.cos(radians);
        val sin = Math.sin(radians);

        val relX = pos.getX() - pivot.getX();
        val relY = pos.getY() - pivot.getY();
        val relZ = pos.getZ() - pivot.getZ();

        val rotatedX = relX * cos + relZ * sin;
        val rotatedZ = -relX * sin + relZ * cos;

        val radians2 = Math.toRadians(angle);
        var offset = 0.02;
        val forwardX = Math.sin(radians2) * offset;
        var forwardZ = -Math.cos(radians2) * offset;

        return new V3(rotatedX + forwardX, relY, rotatedZ + forwardZ).add(pos);
    }

    default WorldObject setPos(V3 pos, int rotation) {
        val mid = pos.add(0.5, 0, 0.5);
        pos = rotateAroundPivot(pos.add(0.5, 0, 0), mid, rotation);
        setPos(pos.add(0, 0.5, 0.5));
        setRotation(new V3(0, rotation, 0));
        return this;
    }

    AbstractElement<?> setPos(V3 pos);

    AbstractElement<?> setRotation(V3 rotation);

}
