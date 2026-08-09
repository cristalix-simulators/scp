package dev.matswuuu.scp.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.scp.arena.timer.configuration.TimerConfig;
import dev.matswuuu.scp.chat.config.ChatConfig;
import dev.matswuuu.scp.game.configuration.GameConfig;
import dev.matswuuu.scp.game.configuration.ItemLimitConfig;
import dev.matswuuu.scp.map.config.MapConfig;
import dev.matswuuu.scp.player.rejoin.RejoinConfig;
import dev.matswuuu.scp.role.reborn.configuration.RebornConfig;
import dev.matswuuu.scp.role.scp.scp035.SCP035Properties;
import dev.matswuuu.scp.role.scp.scp049.SCP049Properties;
import dev.matswuuu.scp.role.scp.scp096.SCP096Properties;
import dev.matswuuu.scp.role.scp.scp106.SCP106Properties;
import dev.matswuuu.scp.role.scp.scp173.SCP173Properties;
import dev.matswuuu.scp.role.scp.scp343.SCP343Properties;
import dev.matswuuu.scp.role.scp.scp939.SCP939Properties;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

public class GameConfigModule extends ConfigModule {

    @Getter
    private ConfigSupplier<GameConfig> gameConfig;
    @Getter
    private ConfigSupplier<ItemLimitConfig> itemLimitConfig;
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
    @Getter
    private ConfigSupplier<SCP096Properties> scp096Config;
    @Getter
    private ConfigSupplier<SCP173Properties> scp173Config;
    @Getter
    private ConfigSupplier<SCP343Properties> scp343Config;
    @Getter
    private ConfigSupplier<SCP939Properties> scp939Config;
    @Getter
    private ConfigSupplier<SCP106Properties> scp106Config;
    @Getter
    private ConfigSupplier<SCP049Properties> scp049Config;
    @Getter
    private ConfigSupplier<SCP035Properties> scp035Config;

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
        this.itemLimitConfig = service.registerConfig(ItemLimitConfig.class, "scp.game.item-limit");
        this.mapConfig = service.registerConfig(MapConfig.class, "scp.map");
        this.timerConfig = service.registerConfig(TimerConfig.class, "scp.timer");
        this.rebornConfig = service.registerConfig(RebornConfig.class, "scp.reborn");
        this.chatConfig = service.registerConfig(ChatConfig.class, "scp.chat");
        this.rejoinConfig = service.registerConfig(RejoinConfig.class, "scp.rejoin");
        this.scp096Config = service.registerConfig(SCP096Properties.class, "scp.role.scp096");
        this.scp173Config = service.registerConfig(SCP173Properties.class, "scp.role.scp173");
        this.scp343Config = service.registerConfig(SCP343Properties.class, "scp.role.scp343");
        this.scp939Config = service.registerConfig(SCP939Properties.class, "scp.role.scp939");
        this.scp106Config = service.registerConfig(SCP106Properties.class, "scp.role.scp106");
        this.scp049Config = service.registerConfig(SCP049Properties.class, "scp.role.scp049");
        this.scp035Config = service.registerConfig(SCP035Properties.class, "scp.role.scp035");
    }

}
