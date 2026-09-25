package dev.matswuuu.scp.mapgen;

import lombok.Data;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

@Data
public class MapGeneratorConfig {

    public static final String DEFAULT_TARGET_DIR = "/server/maps";
    public static final String FILE_NAME = "map-generator.json";
    public static final String CLASSPATH_RESOURCE = "/map-generator.json";

    private Map<String, List<String>> maps = Map.of();
    private String targetDir = DEFAULT_TARGET_DIR;

    @SneakyThrows
    public static MapGeneratorConfig parse(String json, ObjectMapper objectMapper) {
        return objectMapper.readerFor(MapGeneratorConfig.class)
                .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .readValue(json);
    }

    @SneakyThrows
    public static MapGeneratorConfig load(ObjectMapper objectMapper, File dataFolder) {
        var file = new File(dataFolder, FILE_NAME);
        if (file.isFile()) {
            return parse(Files.readString(file.toPath(), StandardCharsets.UTF_8), objectMapper);
        }
        try (var in = MapGeneratorConfig.class.getResourceAsStream(CLASSPATH_RESOURCE)) {
            if (in != null) {
                return parse(IOUtils.toString(in, StandardCharsets.UTF_8), objectMapper);
            }
        }
        return new MapGeneratorConfig();
    }
}
