package dev.matswuuu.scp.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.scp.chat.config.ChatConfig;
import dev.matswuuu.scp.map.config.MapConfig;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

public class GameConfigModule extends ConfigModule {

    @Getter
    private ConfigSupplier<MapConfig> mapConfig;

    @Getter
    private ConfigSupplier<ChatConfig> chatConfig;

    public GameConfigModule(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected void registerConfigs(ConfigurationService service) {
        super.registerConfigs(service);
        this.mapConfig = service.registerConfig(MapConfig.class, "scp.map");
        this.chatConfig = service.registerConfig(ChatConfig.class, "scp.chat");
    }

}
