package dev.matswuuu.scp.queue;

import dev.matswuuu.multiarena.data.queue.QueueData;

import java.util.Collection;
import java.util.UUID;

public interface QueueService {

    void joinQueue(UUID playerId, String name, String type, boolean party);

    void leaveQueue(UUID playerId, boolean party);

    Collection<QueueData> getQueueList(String name, String type);

}
