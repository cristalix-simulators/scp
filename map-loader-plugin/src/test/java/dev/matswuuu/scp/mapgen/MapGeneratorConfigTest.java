package dev.matswuuu.scp.mapgen;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MapGeneratorConfigTest {

    @Test
    @DisplayName("parses named maps with paths and target dir, ignoring unknown fields")
    void parsesNamedMaps() {
        var json = """
                {"maps": {"jungled": ["classpath:/config/rooms/jungled/map.json"]},
                 "targetDir": "/server/maps", "unknownFutureField": 1}""";

        var config = MapGeneratorConfig.parse(json, JsonMapper.builder().build());

        assertThat(config.getMaps())
                .containsEntry("jungled", List.of("classpath:/config/rooms/jungled/map.json"));
        assertThat(config.getTargetDir()).isEqualTo("/server/maps");
    }

    @Test
    @DisplayName("defaults target dir to /server/maps when absent")
    void defaultsTargetDir() {
        var config = MapGeneratorConfig.parse("{\"maps\":{}}", JsonMapper.builder().build());

        assertThat(config.getTargetDir()).isEqualTo("/server/maps");
        assertThat(config.getMaps()).isEmpty();
    }
}
