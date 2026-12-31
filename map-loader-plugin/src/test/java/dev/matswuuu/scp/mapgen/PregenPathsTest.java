package dev.matswuuu.scp.mapgen;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PregenPathsTest {

    @Test
    @DisplayName("builds relative world name as maps/<sanitized-name>/<tail-without-extension>")
    void buildsRelativeWorldName() {
        assertThat(PregenPaths.relativeWorldName("Jungled Complex!", "classpath:/config/rooms/jungled/map.json"))
                .isEqualTo("maps/jungled-complex/map");
    }

    @Test
    @DisplayName("keeps tail when map path has no extension")
    void keepsTailWithoutExtension() {
        assertThat(PregenPaths.relativeWorldName("test", "classpath:/config/rooms/somemap"))
                .isEqualTo("maps/test/somemap");
    }

    @Test
    @DisplayName("dedups colliding world names with numeric suffix")
    void dedupsCollisions() {
        var taken = new HashSet<>(Set.of("maps/a/map"));

        assertThat(PregenPaths.uniqueName("maps/a/map", taken)).isEqualTo("maps/a/map-1");
        assertThat(PregenPaths.uniqueName("maps/a/map", taken)).isEqualTo("maps/a/map-2");
    }
}
