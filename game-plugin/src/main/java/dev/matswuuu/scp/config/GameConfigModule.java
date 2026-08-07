package dev.matswuuu.scp.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.scp.arena.timer.configuration.TimerConfig;
import dev.matswuuu.scp.chat.config.ChatConfig;
import dev.matswuuu.scp.game.configuration.GameConfig;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.player.rejoin.RejoinConfig;
import dev.matswuuu.scp.role.reborn.configuration.RebornConfig;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

public class GameConfigModule extends ConfigModule {

    @Getter
    private ConfigSupplier<GameConfig> gameConfig;
    @Getter
    private ConfigSupplier<MapConfig> mapConfig;
    @Getter
    private ConfigSupplier<TimerConfig> timerConfig;
    @Getter
    private ConfigSupplier<RebornConfig> rebornConfig;
    @Getter
    private ConfigSupplier<ChatConfig> chatConfig;
    @Getter
    private ConfigSupplier<RejoinConfig> rejoinConfig;

    public GameConfigModule(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected String getDir() {
        return "game";
    }

    @Override
    protected void registerConfigs(ConfigurationService service) {
        super.registerConfigs(service);
        this.gameConfig = service.registerConfig(GameConfig.class, "scp.game");
        this.mapConfig = service.registerConfig(MapConfig.class, "scp.map");
        this.timerConfig = service.registerConfig(TimerConfig.class, "scp.timer");
        this.rebornConfig = service.registerConfig(RebornConfig.class, "scp.reborn");
        this.chatConfig = service.registerConfig(ChatConfig.class, "scp.chat");
        this.rejoinConfig = service.registerConfig(RejoinConfig.class, "scp.rejoin");
    }

}
