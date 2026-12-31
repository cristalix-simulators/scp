package dev.matswuuu.scp.player.packet;

import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerCanRejoinPackage extends CorePackage {

    UUID arenaId;
    UUID playerId;
    String realmId;
    long untilTime;

}
