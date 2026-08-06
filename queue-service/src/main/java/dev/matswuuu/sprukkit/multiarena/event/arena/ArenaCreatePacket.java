package dev.matswuuu.sprukkit.multiarena.event.arena;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import ru.cristalix.core.network.CorePackage;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
public class ArenaCreatePacket extends CorePackage {

    private final String name;
    private final String type;
    private final Collection<UUID> players;
    private final Map<UUID, Map<String, String>> playerMetadata;

}
