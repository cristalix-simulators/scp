package dev.matswuuu.scp.queue.ban;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public interface QueueBanService {

    boolean isBanned(UUID playerId);

    void ban(UUID playerId, long duration, TimeUnit timeUnit);

    default void ban(UUID playerId, long millis) {
        ban(playerId, millis, TimeUnit.MILLISECONDS);
    }

    String getUnbanMessage(UUID playerId);

    Collection<UUID> filterPlayers(Collection<UUID> players);

}
