package dev.matswuuu.scp.mapgen;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class MapGeneratorConfigLoadTest {

    @Test
    @DisplayName("loads config from data folder file when present")
    void loadsFromDataFolder(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("map-generator.json"), "{\"maps\":{\"a\":[\"p\"]}}");

        var config = MapGeneratorConfig.load(JsonMapper.builder().build(), dir.toFile());

        assertThat(config.getMaps()).containsKeys("a");
    }

    @Test
    @DisplayName("falls back to empty config when no file and no classpath resource")
    void fallsBackToEmpty(@TempDir Path dir) {
        var config = MapGeneratorConfig.load(JsonMapper.builder().build(), dir.toFile());

        assertThat(config.getMaps()).isEmpty();
        assertThat(config.getTargetDir()).isEqualTo("/server/maps");
    }
}
