package dev.matswuuu.scp.mapgen;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Non-destructive index of the pregenerated world templates produced by startup pregeneration.
 * <p>
 * Templates are immutable and REUSABLE: they are never handed out, consumed or removed, only
 * copied. A lookup always keeps returning the same template, so any number of arenas can be
 * served from the same pregenerated world without a second request finding an empty pool.
 */
public final class PregenTemplates {

    private final Map<String, Template> byPath = new ConcurrentHashMap<>();
    private final Map<String, Template> byName = new ConcurrentHashMap<>();

    /**
     * Registers a pregenerated template, keyed by its map path and additionally by its map name.
     * <p>
     * First registration wins for both keys, so a second path of an already registered map name
     * never steals the name key and name-keyed lookups stay deterministic instead of
     * last-write-wins.
     *
     * @param mapName   configured map name, e.g. {@code jungled}
     * @param mapPath   map path a load request carries, e.g. {@code classpath:/config/rooms/jungled/map.json}
     * @param worldName pregenerated world name relative to the world container, e.g. {@code maps/jungled/map}
     * @return the stored template: the already registered one when the map path is already known,
     * otherwise the newly registered one
     */
    public Template register(String mapName, String mapPath, String worldName) {
        var template = new Template(mapName, mapPath, worldName);
        var existing = byPath.putIfAbsent(mapPath, template);
        byName.putIfAbsent(mapName, template);
        return existing != null ? existing : template;
    }

    /**
     * Looks a template up by map path first, then by map name, without consuming it.
     *
     * @param key map path or map name of a load request
     * @return the template, or {@code null} if the key is unknown
     */
    public Template find(String key) {
        if (key == null) {
            return null;
        }
        var template = byPath.get(key);
        return template != null ? template : byName.get(key);
    }

    /**
     * @return how many distinct templates are available
     */
    public int size() {
        return byPath.size();
    }

    /**
     * Derives, in one step, where the per-arena world copy is written and the world name the game
     * server is told to load, so the two can never diverge.
     * <p>
     * The reply name is the copy directory RELATIVISED against this generator's own world
     * container, because that is exactly how the game server resolves it against its own
     * container. Relativising rather than taking the last segment keeps nested layouts correct:
     * for container {@code /server} and world path {@code /server/a/b} the name is
     * {@code a/b/<arenaId>}, whereas the last segment would silently reply {@code b/<arenaId>} and
     * the game server would load a world that does not exist.
     * <p>
     * Because the name is derived by relativising, the sent world path MUST be a strict descendant
     * of the generator's world container. Both sides are resolved to absolute and normalised first,
     * so a relative container such as Bukkit's default {@code "."} is handled and {@code ..}
     * segments cannot escape either; anything outside the container is rejected loudly rather than
     * producing a name the game server resolves somewhere else. Confining it also matters because
     * the copy deletes its destination directory before writing.
     *
     * @param worldContainer this generator's world container
     * @param worldPath      the absolute world path the game server sent
     * @param arenaId        id of the arena the world is copied for
     * @return the copy directory and the container-relative reply name
     * @throws IllegalArgumentException if the world path is blank, relative, or not a strict
     *                                  descendant of the world container
     */
    public static ArenaWorld arenaWorld(Path worldContainer, String worldPath, UUID arenaId) {
        Objects.requireNonNull(worldContainer, "worldContainer must not be null");
        Objects.requireNonNull(arenaId, "arenaId must not be null");

        // Bukkit.getWorldContainer() is the default "." on these servers, so the container arrives
        // RELATIVE while the game server sends an ABSOLUTE world path. Both sides are resolved to
        // absolute before they are compared: normalising "." on its own collapses it to the EMPTY
        // path, which prefixes nothing and would reject every request. The pregenerated templates
        // already resolve against the same working directory, so this introduces no new assumption.
        var container = worldContainer.toAbsolutePath().normalize();
        var sent = requireWorldPath(worldPath).toAbsolutePath().normalize();
        if (sent.equals(container) || !sent.startsWith(container)) {
            throw new IllegalArgumentException("World path must be a strict descendant of the generator"
                    + " world container '" + container + "', got '" + worldPath + "'");
        }

        var dir = sent.resolve(arenaId.toString());
        var name = container.relativize(dir).toString().replace(File.separatorChar, '/');
        return new ArenaWorld(dir, name);
    }

    /** Where the generator writes a per-arena world copy, and the name the game server loads. */
    public record ArenaWorld(Path dir, String name) {
    }

    private static Path requireWorldPath(String worldPath) {
        if (worldPath == null || worldPath.isBlank()) {
            throw new IllegalArgumentException("World path must not be blank");
        }
        var path = Paths.get(worldPath);
        if (!path.isAbsolute()) {
            throw new IllegalArgumentException("World path must be absolute, got '" + worldPath + "'");
        }
        return path;
    }

    /**
     * A pregenerated world template, safe to serve to any number of arenas as long as it is copied
     * instead of loaded directly.
     *
     * @param mapName   configured map name
     * @param mapPath   map path a load request carries
     * @param worldName pregenerated world name relative to the world container
     */
    public record Template(String mapName, String mapPath, String worldName) {
    }
}
