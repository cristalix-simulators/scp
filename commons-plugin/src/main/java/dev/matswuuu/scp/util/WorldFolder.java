package dev.matswuuu.scp.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks that a folder really is a loadable Minecraft world, so a missing or unusable world folder
 * can never be mistaken for one.
 * <p>
 * {@code Bukkit.createWorld(WorldCreator)} fabricates a brand-new {@code WorldType.NORMAL} world
 * with structures when the folder is absent or has no {@code level.dat}, and it logs nothing. That
 * is the whole reason a bad handoff between the map generator and the game server used to show up as
 * "players spawned in a vanilla generated world" with no error anywhere. Validating the folder
 * BEFORE loading it turns that silence into a log line naming the exact file that is wrong.
 * <p>
 * What that can and cannot tell apart, stated plainly so the check is not over-read:
 * <ul>
 *   <li>Only the {@code level.dat} check rules out a fabricated world, and only because it runs
 *       BEFORE {@code createWorld}. Once Bukkit has fabricated the world it has written a
 *       {@code level.dat} and generated spawn chunks, so the folder is then indistinguishable from a
 *       small real one — the region check passes on it as well.</li>
 *   <li>The {@code region} check guards a different failure: a world folder that has a
 *       {@code level.dat} but no chunks loads successfully as an empty/void world, which is just as
 *       wrong for us as a missing folder.</li>
 *   <li>Neither check can detect a copy that was truncated but still has one surviving
 *       {@code .mca} file: that folder is indistinguishable from a small world here, and only loading
 *       it reveals the void.</li>
 * </ul>
 * <p>
 * Deliberately free of any Bukkit dependency so both ends of the handoff can share it and it stays
 * unit-testable off a server.
 */
public final class WorldFolder {

    private static final String LEVEL_DAT = "level.dat";
    private static final String REGION = "region";
    private static final String CHUNK_SUFFIX = ".mca";

    private WorldFolder() {
    }

    /**
     * Validates a Minecraft 1.12 (Anvil format) world folder.
     * <p>
     * Never throws for bad input: a null path, an unusable folder and a folder that cannot be
     * inspected at all (a security manager, a refusing provider) are all reported as problems,
     * because a validator that blows up at the call site is a validator whose verdict is lost, and
     * this one now stands between a bad handoff and a fabricated world. All problems are reported,
     * not just the first, so one log line is enough to diagnose the folder.
     *
     * @param dir world folder to check, may be {@code null}
     * @return every problem found, in a stable order; {@link List#of()} when the folder is a usable
     *         world
     */
    public static List<String> validate(Path dir) {
        if (dir == null) {
            return List.of("world folder path must not be null");
        }

        var problems = new ArrayList<String>();
        if (!Files.exists(dir)) {
            problems.add("world folder directory does not exist: " + dir);
            return List.copyOf(problems);
        }
        if (!Files.isDirectory(dir)) {
            problems.add("world folder is not a directory: " + dir);
            return List.copyOf(problems);
        }
        try {
            validateLevelDat(dir, problems);
            validateRegion(dir, problems);
        } catch (RuntimeException e) {
            // The checks below report IOException themselves; anything else (a SecurityException, a
            // provider refusing to answer) becomes a problem too, so the caller always gets a verdict.
            problems.add("could not be inspected: " + dir + ": " + e);
        }
        return List.copyOf(problems);
    }

    private static void validateLevelDat(Path dir, List<String> problems) {
        var levelDat = dir.resolve(LEVEL_DAT);
        if (!Files.exists(levelDat)) {
            problems.add(LEVEL_DAT + " is missing from world folder: " + dir);
        } else if (!Files.isRegularFile(levelDat)) {
            problems.add(LEVEL_DAT + " is not a regular file: " + levelDat);
        }
    }

    private static void validateRegion(Path dir, List<String> problems) {
        var region = dir.resolve(REGION);
        if (!Files.exists(region)) {
            problems.add(REGION + " directory is missing from world folder: " + dir);
            return;
        }
        if (!Files.isDirectory(region)) {
            problems.add(REGION + " is not a directory: " + region);
            return;
        }
        // Guards a failure the level.dat check cannot: a world with a level.dat but no chunk file
        // loads successfully as an empty/void world, which is just as wrong for us as a missing
        // folder: it would look like a successfully loaded but empty map. Note this says nothing
        // about a fabricated world (Bukkit generates spawn chunks, so one passes here) nor about a
        // truncated copy (one surviving .mca is indistinguishable from a small world).
        try (var entries = Files.newDirectoryStream(region)) {
            for (var entry : entries) {
                if (entry.getFileName().toString().endsWith(CHUNK_SUFFIX)) {
                    return;
                }
            }
            problems.add(REGION + " contains no *" + CHUNK_SUFFIX + " chunk file: " + region);
        } catch (IOException e) {
            problems.add("could not be inspected: " + region + ": " + e);
        }
    }
}
