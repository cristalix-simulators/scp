package dev.matswuuu.scp.mapgen;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PregenTemplatesTest {

    private static final String MAP_NAME = "jungled";
    private static final String MAP_PATH = "classpath:/config/rooms/jungled/map.json";
    private static final String OTHER_MAP_PATH = "classpath:/config/rooms/jungled/other.json";
    private static final String WORLD_NAME = "maps/jungled/map";
    private static final String CONTAINER = "/server";
    private static final String WORLD_PATH = "/server/arena";
    private static final String CONTAINMENT_PREFIX =
            "World path must be a strict descendant of the generator world container";
    private static final UUID ARENA_ID = UUID.fromString("11111111-2222-3333-4444-555555555555");

    @Test
    @DisplayName("keeps a pregenerated template reusable across repeated requests instead of handing it out once")
    void keepsTemplateReusable() {
        var templates = new PregenTemplates();
        templates.register(MAP_NAME, MAP_PATH, WORLD_NAME);

        var first = templates.find(MAP_PATH);
        assertThat(first).isNotNull();
        assertThat(first.mapName()).isEqualTo(MAP_NAME);
        assertThat(first.worldName()).isEqualTo(WORLD_NAME);

        for (var i = 0; i < 3; i++) {
            assertThat(templates.find(MAP_PATH)).isSameAs(first);
        }
        assertThat(templates.size()).isEqualTo(1);
    }

    @Test
    @DisplayName("resolves a request keyed by the map path to that path's own template")
    void resolvesByMapPath() {
        var templates = new PregenTemplates();
        templates.register(MAP_NAME, MAP_PATH, WORLD_NAME);
        templates.register(MAP_NAME, OTHER_MAP_PATH, "maps/jungled/other");

        assertThat(templates.find(MAP_PATH).worldName()).isEqualTo(WORLD_NAME);
        assertThat(templates.find(OTHER_MAP_PATH).worldName()).isEqualTo("maps/jungled/other");
        assertThat(templates.size()).isEqualTo(2);
    }

    @Test
    @DisplayName("resolves a name-keyed request to the first registered path and does not let a later path steal the name key")
    void resolvesByMapName() {
        var templates = new PregenTemplates();
        var first = templates.register(MAP_NAME, MAP_PATH, WORLD_NAME);
        templates.register(MAP_NAME, OTHER_MAP_PATH, "maps/jungled/other");

        assertThat(templates.find(MAP_NAME)).isSameAs(first);
        assertThat(templates.find(MAP_NAME).mapPath()).isEqualTo(MAP_PATH);
    }

    @Test
    @DisplayName("returns no template for an unknown key instead of throwing")
    void returnsNullForUnknownKey() {
        var templates = new PregenTemplates();
        templates.register(MAP_NAME, MAP_PATH, WORLD_NAME);

        assertThat(templates.find("classpath:/config/rooms/unknown/map.json")).isNull();
        assertThat(templates.find("")).isNull();
        assertThat(templates.find(null)).isNull();
        assertThat(new PregenTemplates().find(MAP_NAME)).isNull();
        assertThat(new PregenTemplates().size()).isZero();
    }

    @Test
    @DisplayName("returns the already-stored template when the same map path is registered twice")
    void returnsStoredTemplateForDuplicatePath() {
        var templates = new PregenTemplates();
        var first = templates.register(MAP_NAME, MAP_PATH, WORLD_NAME);

        assertThat(templates.register(MAP_NAME, MAP_PATH, WORLD_NAME)).isSameAs(first);
        assertThat(templates.find(MAP_PATH)).isSameAs(first);
        assertThat(templates.size()).isEqualTo(1);
    }

    @Test
    @DisplayName("derives the per-arena world dir and the per-arena reply name from the sent world path")
    void derivesArenaWorldDirAndName() {
        var arenaWorld = PregenTemplates.arenaWorld(Paths.get(CONTAINER), WORLD_PATH, ARENA_ID);

        assertThat(arenaWorld.dir()).isEqualTo(Paths.get(WORLD_PATH + "/" + ARENA_ID));
        assertThat(arenaWorld.name()).isEqualTo("arena/" + ARENA_ID);
    }

    @Test
    @DisplayName("derives the reply name by relativising against the container so a nested layout does not misload")
    void derivesNestedLayoutNameRelativeToContainer() {
        var arenaWorld = PregenTemplates.arenaWorld(Paths.get(CONTAINER), "/server/a/b", ARENA_ID);

        assertThat(arenaWorld.dir()).isEqualTo(Paths.get("/server/a/b/" + ARENA_ID));
        assertThat(arenaWorld.name()).isEqualTo("a/b/" + ARENA_ID);
    }

    @Test
    @DisplayName("derives the arena world under a different container root instead of assuming one")
    void derivesArenaWorldUnderDifferentContainerRoot() {
        var arenaWorld = PregenTemplates.arenaWorld(Paths.get("/opt/mc"), "/opt/mc/arena", ARENA_ID);

        assertThat(arenaWorld.dir()).isEqualTo(Paths.get("/opt/mc/arena/" + ARENA_ID));
        assertThat(arenaWorld.name()).isEqualTo("arena/" + ARENA_ID);
    }

    @Test
    @DisplayName("resolves a relative world container, which is what Bukkit actually reports, against an absolute world path")
    void acceptsRelativeWorldContainer() {
        // Bukkit.getWorldContainer() is the default "." on these servers, so the container arrives
        // RELATIVE while the game server sends an ABSOLUTE world path. Normalising "." alone
        // collapses it to the empty path, which then matches nothing and rejects every request.
        var relative = Paths.get(".");
        var sentFromGameServer = relative.toAbsolutePath().normalize().resolve("arena").toString();
        var sent = Paths.get(sentFromGameServer).normalize();

        var arenaWorld = PregenTemplates.arenaWorld(relative, sentFromGameServer, ARENA_ID);

        assertThat(arenaWorld.dir()).isEqualTo(sent.resolve(ARENA_ID.toString()));
        assertThat(arenaWorld.name()).isEqualTo("arena/" + ARENA_ID);
    }

    @Test
    @DisplayName("still rejects a world path outside a relative world container")
    void rejectsWorldPathOutsideRelativeContainer() {
        assertThatThrownBy(() -> PregenTemplates.arenaWorld(Paths.get("."), "/etc", ARENA_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith(CONTAINMENT_PREFIX);
    }

    @Test
    @DisplayName("rejects a world path outside the container because the copy deletes the destination first")
    void rejectsWorldPathOutsideContainer() {
        assertThatThrownBy(() -> PregenTemplates.arenaWorld(Paths.get(CONTAINER), "/etc", ARENA_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith(CONTAINMENT_PREFIX);
        assertThatThrownBy(() -> PregenTemplates.arenaWorld(Paths.get(CONTAINER), "/other/arena", ARENA_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith(CONTAINMENT_PREFIX);
    }

    @Test
    @DisplayName("rejects a world path that normalises out of the container via '..'")
    void rejectsWorldPathEscapingContainer() {
        assertThatThrownBy(() -> PregenTemplates.arenaWorld(Paths.get(CONTAINER), "/server/arena/../..", ARENA_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith(CONTAINMENT_PREFIX);
    }

    @Test
    @DisplayName("rejects a world path equal to the container because the arena world would land in the world root")
    void rejectsWorldPathEqualToContainer() {
        assertThatThrownBy(() -> PregenTemplates.arenaWorld(Paths.get(CONTAINER), CONTAINER, ARENA_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith(CONTAINMENT_PREFIX);
    }

    @Test
    @DisplayName("rejects a blank world path because the copy must land where the game server looks")
    void rejectsBlankWorldPath() {
        assertThatThrownBy(() -> PregenTemplates.arenaWorld(Paths.get(CONTAINER), null, ARENA_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("World path must not be blank");
        assertThatThrownBy(() -> PregenTemplates.arenaWorld(Paths.get(CONTAINER), "  ", ARENA_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("World path must not be blank");
    }

    @Test
    @DisplayName("rejects a relative world path because it cannot be checked against the container")
    void rejectsRelativeWorldPath() {
        assertThatThrownBy(() -> PregenTemplates.arenaWorld(Paths.get(CONTAINER), "arena", ARENA_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith("World path must be absolute");
    }

    @Test
    @DisplayName("derives a different target dir per arena id from the same template so arenas never share a world")
    void derivesIndependentTargetPerArena() {
        var templates = new PregenTemplates();
        var template = templates.register(MAP_NAME, MAP_PATH, WORLD_NAME);
        var secondArena = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

        var first = PregenTemplates.arenaWorld(Paths.get(CONTAINER), WORLD_PATH, ARENA_ID);
        var second = PregenTemplates.arenaWorld(Paths.get(CONTAINER), WORLD_PATH, secondArena);

        assertThat(first.dir()).isNotEqualTo(second.dir());
        assertThat(first.name()).isNotEqualTo(second.name());
        assertThat(templates.find(MAP_PATH)).isSameAs(template);
    }
}
