package dev.matswuuu.scp.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.scp.mapgen.MapGeneratorConfig;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

public class MapGeneratorConfigModule extends ConfigModule {

    @Getter
    private ConfigSupplier<MapGeneratorConfig> mapGeneratorConfig;

    public MapGeneratorConfigModule(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected String getDir() {
        return "mapgen";
    }

    @Override
    protected void registerConfigs(ConfigurationService service) {
        // Intentionally not calling super: the generator needs no shared
        // realm/permission/role configs, so it must not fail when they are absent.
        this.mapGeneratorConfig = service.registerConfig(MapGeneratorConfig.class, MapGeneratorConfig.CONFIG_KEY);
    }
}
