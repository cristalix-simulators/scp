package dev.matswuuu.scp.arena;

import java.util.concurrent.TimeUnit;

/**
 * Decides whether an arena that the core's idle rule would close may instead be kept alive because it
 * is still waiting for its map.
 *
 * <p>The core closes any arena that has sat for {@code MAX_IDLE_TIME} (10s) with no players in it,
 * checked every 5s. A map load cannot finish in that budget: the request is sent while the arena is
 * being created, and the reply comes back only after the map service has generated or copied a world
 * and the server has loaded it. An arena waiting for its map is therefore closed and dropped from the
 * active list long before the reply arrives, and the reply is then discarded as belonging to no
 * active arena. Waiting for a map is not idleness, so it must not be judged by the idle rule.
 *
 * <p>The exemption has a matching obligation, which {@code GameSCPMapService} discharges: an arena
 * whose map can no longer arrive must be closed by hand, because the core's rule spares an arena that
 * has a player and the queued players are exactly who is waiting in it.
 */
public final class ArenaIdlePolicy {

    /**
     * An arena still waiting for its map is closed once it is strictly older than this. A real load
     * takes around a minute, and a first on-demand generation longer, so this is generous on purpose:
     * it only exists so a load reply that never comes - the protocol has no failure packet - cannot
     * pin an arena, and its players, for good.
     */
    public static final long MAP_LOAD_MAX_WAIT_MILLIS = TimeUnit.MINUTES.toMillis(5);

    private ArenaIdlePolicy() {
    }

    /**
     * @param coreWouldClose what the core's idle rule decided: true only for an arena with no
     *                       players that has outlived the core's idle budget
     * @param awaitingMap     whether the arena is still waiting for its map world
     * @param ageMillis       how long the arena has existed. This stands in for how long it has been
     *                       waiting, which it does exactly because the map is requested as the arena
     *                       is constructed; a second request, or a request retried later, would need a
     *                       request timestamp of its own instead of this
     * @return whether the arena should be closed now
     */
    public static boolean shouldClose(boolean coreWouldClose, boolean awaitingMap, long ageMillis) {
        if (!coreWouldClose) {
            // The core keeps it, so it is either occupied or still young. Closing an arena that has
            // players is never this policy's decision to make.
            return false;
        }
        if (!awaitingMap) {
            return true;
        }
        return ageMillis > MAP_LOAD_MAX_WAIT_MILLIS;
    }
}
