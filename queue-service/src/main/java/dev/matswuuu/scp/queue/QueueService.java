package dev.matswuuu.scp.queue;

import dev.matswuuu.sprukkit.multiarena.data.queue.QueueData;
import dev.matswuuu.sprukkit.multiarena.data.queue.QueueProperties;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface QueueService {

    @NotNull
    Collection<QueueData> addPlayers(String queueId,
                                     QueueProperties queueProperties,
                                     Map<UUID, Map<String, String>> players);

    @NotNull
    Collection<QueueData> removePlayers(Collection<UUID> players);

}
