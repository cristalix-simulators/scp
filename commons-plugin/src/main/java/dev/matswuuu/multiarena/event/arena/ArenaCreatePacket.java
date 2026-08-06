package dev.matswuuu.multiarena.event.arena;

import lombok.Data;
import lombok.EqualsAndHashCode;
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
