package dev.matswuuu.scp.item.weapon.gun;

import dev.xdark.clientapi.entity.Entity;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ShotBullet {

    UUID shooter;
    Entity entity;
    double maxDistance;
    V3 startPos;

}
