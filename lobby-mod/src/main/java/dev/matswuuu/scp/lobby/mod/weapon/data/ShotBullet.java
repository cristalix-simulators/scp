package dev.matswuuu.scp.lobby.mod.weapon.data;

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
    V3 startPos;

}
