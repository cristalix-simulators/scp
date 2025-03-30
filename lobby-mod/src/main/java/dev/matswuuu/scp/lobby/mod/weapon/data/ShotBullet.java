package dev.matswuuu.scp.lobby.mod.weapon.data;

import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ShotBullet {

    UUID shooter;
    Entity entity;
    V3 start;
    double distance;
    MutableV3 direction;

}
