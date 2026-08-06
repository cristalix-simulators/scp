package dev.matswuuu.sprukkit.multiarena.event.queue;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import ru.cristalix.core.network.CorePackage;

import java.util.Collection;
import java.util.UUID;

@Builder
@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@RequiredArgsConstructor
public class PlayersLeaveQueueEvent extends CorePackage {

    Collection<UUID> players;

}
