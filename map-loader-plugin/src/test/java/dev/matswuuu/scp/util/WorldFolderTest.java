package dev.matswuuu.scp.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class WorldFolderTest {

    private static final String LEVEL_DAT = "level.dat";
    private static final String REGION = "region";

    @Test
    @DisplayName("reports no problem for a complete world folder, so a valid map is never blocked")
    void acceptsCompleteWorldFolder(@TempDir Path tempDir) throws IOException {
        var world = world(tempDir);
        chunk(world, "r.0.0.mca");

        assertThat(WorldFolder.validate(world)).isEmpty();
    }

    @Test
    @DisplayName("reports a missing world directory instead of letting it be fabricated as a vanilla world")
    void reportsMissingDirectory(@TempDir Path tempDir) {
        var world = tempDir.resolve("absent");

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).contains(world.toString());
    }

    @Test
    @DisplayName("reports a world path that is a regular file instead of following it blindly")
    void reportsPathThatIsNotADirectory(@TempDir Path tempDir) throws IOException {
        var world = tempDir.resolve("world");
        Files.writeString(world, "not a world");

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).contains(world.toString());
    }

    @Test
    @DisplayName("reports a missing level.dat, the marker whose absence makes Bukkit fabricate a vanilla world")
    void reportsMissingLevelDat(@TempDir Path tempDir) throws IOException {
        var world = Files.createDirectories(tempDir.resolve("world"));
        chunk(world, "r.0.0.mca");

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).contains(LEVEL_DAT);
    }

    @Test
    @DisplayName("reports a level.dat that is not a regular file")
    void reportsLevelDatThatIsNotAFile(@TempDir Path tempDir) throws IOException {
        var world = world(tempDir);
        chunk(world, "r.0.0.mca");
        Files.delete(world.resolve(LEVEL_DAT));
        Files.createDirectories(world.resolve(LEVEL_DAT));

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).contains(LEVEL_DAT, "is not a regular file");
    }

    @Test
    @DisplayName("reports a missing region directory next to a present level.dat")
    void reportsMissingRegion(@TempDir Path tempDir) throws IOException {
        var world = Files.createDirectories(tempDir.resolve("world"));
        Files.writeString(world.resolve(LEVEL_DAT), "not a real level.dat");

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).contains(REGION);
    }

    @Test
    @DisplayName("reports a region that is not a directory")
    void reportsRegionThatIsNotADirectory(@TempDir Path tempDir) throws IOException {
        var world = world(tempDir);
        Files.delete(world.resolve(REGION));
        Files.writeString(world.resolve(REGION), "not a region directory");

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).contains(REGION, "is not a directory");
    }

    @Test
    @DisplayName("reports an empty region, which loads as an empty world instead of the requested map")
    void reportsEmptyRegion(@TempDir Path tempDir) throws IOException {
        var world = world(tempDir);

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).contains(REGION);
    }

    @Test
    @DisplayName("does not count a non-chunk file in the region as terrain")
    void reportsRegionWithOnlyANonChunkFile(@TempDir Path tempDir) throws IOException {
        var world = world(tempDir);
        chunk(world, "notes.txt");

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).contains(REGION);
    }

    @Test
    @DisplayName("accepts any chunk file name in the region, not just r.0.0.mca")
    void acceptsAnyChunkFileName(@TempDir Path tempDir) throws IOException {
        var world = world(tempDir);
        chunk(world, "r.-3.17.mca");

        assertThat(WorldFolder.validate(world)).isEmpty();
    }

    @Test
    @DisplayName("reports every problem at once, so one log line is enough to diagnose the folder")
    void reportsEveryProblem(@TempDir Path tempDir) throws IOException {
        var world = Files.createDirectories(tempDir.resolve("world"));
        chunk(world, "notes.txt");

        var problems = WorldFolder.validate(world);

        assertThat(problems).hasSize(2);
        assertThat(problems).anyMatch(problem -> problem.contains(LEVEL_DAT));
        assertThat(problems).anyMatch(problem -> problem.contains(REGION));
        assertThat(problems).allSatisfy(problem -> {
            assertThat(problem).isNotBlank();
            assertThat(problem).contains(world.toString());
        });
    }

    @Test
    @DisplayName("starts every problem with a lowercase marker, so problems read as one folded line")
    void startsProblemsWithALowercaseMarker(@TempDir Path tempDir) throws IOException {
        var world = Files.createDirectories(tempDir.resolve("world"));
        chunk(world, "notes.txt");

        assertThat(WorldFolder.validate(world))
                .allSatisfy(problem -> assertThat(Character.isUpperCase(problem.charAt(0))).isFalse());
    }

    @Test
    @DisplayName("returns an unmodifiable problem list, so a caller cannot silence a reported problem")
    void returnsUnmodifiableList(@TempDir Path tempDir) {
        var problems = WorldFolder.validate(tempDir.resolve("absent"));

        assertThatThrownBy(() -> problems.add("ignored"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("reports a null path instead of throwing, so validation never breaks the caller")
    void reportsNullPath() {
        var problems = WorldFolder.validate(null);

        assertThat(problems).hasSize(1);
        assertThat(problems.getFirst()).isNotBlank();
    }

    @Test
    @DisplayName("reports an unreadable region instead of throwing, so a permission problem is diagnosable")
    void reportsUnreadableRegion(@TempDir Path tempDir) throws IOException {
        var world = world(tempDir);
        chunk(world, "r.0.0.mca");
        var region = world.resolve(REGION);
        region.toFile().setReadable(false, false);
        try {
            assumeTrue(!isReadable(region),
                    "the test user can read a mode-000 directory, so the failure cannot be reproduced");
            var problems = WorldFolder.validate(world);

            assertThat(problems).hasSize(1);
            assertThat(problems.getFirst()).contains("could not be inspected", region.toString());
        } finally {
            // The temp directory cleanup has to be able to walk the tree again.
            region.toFile().setReadable(true, false);
        }
    }

    /**
     * @return {@code dir} if it can be opened for reading, which a root test user always can
     */
    private static boolean isReadable(Path dir) {
        try (var entries = Files.newDirectoryStream(dir)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * @return a world folder holding {@code level.dat} and an empty {@code region} directory, i.e.
     *         everything a caller may have to complete before the world is usable
     */
    private Path world(Path tempDir) throws IOException {
        var world = Files.createDirectories(tempDir.resolve("world"));
        Files.writeString(world.resolve(LEVEL_DAT), "not a real level.dat");
        Files.createDirectories(world.resolve(REGION));
        return world;
    }

    /**
     * @return {@code name} written into the world's {@code region} directory, creating it if needed
     */
    private Path chunk(Path world, String name) throws IOException {
        var region = Files.createDirectories(world.resolve(REGION));
        return Files.writeString(region.resolve(name), "not a real chunk");
    }
}
