package dev.matswuuu.scp.item.weapon.gun;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.FakeEntity;
import lombok.*;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.math.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ShotBullet {

    UUID shooter;
    FakeEntity entity;
    double maxDistance;
    V3 startPos;

}
