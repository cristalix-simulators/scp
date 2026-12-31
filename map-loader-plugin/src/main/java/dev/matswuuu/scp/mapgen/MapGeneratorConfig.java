package dev.matswuuu.scp.mapgen;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.SneakyThrows;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Data
public class MapGeneratorConfig {

    public static final String DEFAULT_TARGET_DIR = "/server/maps";
    public static final String CONFIG_KEY = "scp.mapGenerator";

    private Map<@NotBlank String, @NotEmpty List<@NotBlank String>> maps = Map.of();
    private String targetDir = DEFAULT_TARGET_DIR;

    @SneakyThrows
    public static MapGeneratorConfig parse(String json, ObjectMapper objectMapper) {
        return objectMapper.readerFor(MapGeneratorConfig.class)
                .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .readValue(json);
    }
}
