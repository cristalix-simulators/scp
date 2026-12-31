package dev.matswuuu.scp.arena;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class ArenaIdlePolicyTest {

    private static long seconds(long value) {
        return TimeUnit.SECONDS.toMillis(value);
    }

    @Test
    @DisplayName("keeps a playerless arena alive while it waits for its map, past the core idle budget")
    void keepsArenaAliveWhileAwaitingMap() {
        // The core closes a playerless arena after 10s, but a real map load takes ~60s, so the wait
        // must not be mistaken for idleness. This is the regression that discarded every map.
        // First argument: the core's own idle rule already said close.
        assertThat(ArenaIdlePolicy.shouldClose(true, true, seconds(30))).isFalse();
        assertThat(ArenaIdlePolicy.shouldClose(true, true, seconds(59))).isFalse();
    }

    @Test
    @DisplayName("pins the map wait cap, which the other tests assume is comfortably over a minute")
    void pinsTheMapWaitCap() {
        // Asserted separately because the boundary tests use the constant on both sides: lowering it
        // would leave them green while quietly contradicting the 59s a real load is given above.
        assertThat(ArenaIdlePolicy.MAP_LOAD_MAX_WAIT_MILLIS).isEqualTo(TimeUnit.MINUTES.toMillis(5));
    }

    @Test
    @DisplayName("keeps an arena alive right up to the map wait cap")
    void keepsArenaAliveAtTheMapWaitCap() {
        // The cap is a strict '>', so an arena exactly at the cap is still kept. Pinning this is what
        // stops the cap quietly becoming a millisecond earlier than it reads.
        assertThat(ArenaIdlePolicy.shouldClose(true, true, ArenaIdlePolicy.MAP_LOAD_MAX_WAIT_MILLIS))
                .isFalse();
    }

    @Test
    @DisplayName("closes an arena that is still waiting for a map once the wait cap is exceeded")
    void closesArenaAfterMapWaitCap() {
        assertThat(ArenaIdlePolicy.shouldClose(true, true, ArenaIdlePolicy.MAP_LOAD_MAX_WAIT_MILLIS + 1))
                .isTrue();
    }

    @Test
    @DisplayName("defers to the core idle rule when the arena is not waiting for a map")
    void defersToCoreRuleWhenNotAwaitingMap() {
        assertThat(ArenaIdlePolicy.shouldClose(true, false, seconds(11))).isTrue();
        assertThat(ArenaIdlePolicy.shouldClose(false, false, seconds(11))).isFalse();
    }

    @Test
    @DisplayName("never closes an arena that has players, whatever the core rule says")
    void neverClosesOccupiedArena() {
        assertThat(ArenaIdlePolicy.shouldClose(false, true, TimeUnit.DAYS.toMillis(1))).isFalse();
        assertThat(ArenaIdlePolicy.shouldClose(false, false, TimeUnit.DAYS.toMillis(1))).isFalse();
    }
}
