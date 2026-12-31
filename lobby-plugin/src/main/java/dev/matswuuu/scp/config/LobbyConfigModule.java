package dev.matswuuu.scp.config;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.config.ConfigurationService;
import dev.matswuuu.scp.database.MongoConfig;
import dev.matswuuu.scp.leaderboard.LeaderboardConfig;
import dev.matswuuu.scp.season.SeasonConfig;
import dev.matswuuu.scp.reward.WinRewardConfig;
import dev.matswuuu.scp.target.configuration.TargetEntityConfig;
import dev.matswuuu.multiarena.arena.configuration.MultiArenaConfig;
import dev.matswuuu.multiarena.configuration.LobbyConfig;
import lombok.Getter;
import tools.jackson.databind.ObjectMapper;

public class LobbyConfigModule extends ConfigModule {

    @Getter
    private ConfigSupplier<MongoConfig> mongoConfig;
    @Getter
    private ConfigSupplier<LeaderboardConfig> leaderboardConfig;
    @Getter
    private ConfigSupplier<SeasonConfig> seasonConfig;
    @Getter
    private ConfigSupplier<TargetEntityConfig> targetEntityConfig;
    @Getter
    private ConfigSupplier<LobbyConfig> lobbyConfig;
    @Getter
    private ConfigSupplier<MultiArenaConfig> arenaConfig;
    @Getter
    private ConfigSupplier<WinRewardConfig> winRewardConfig;

    public LobbyConfigModule(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected String getDir() {
        return "lobby";
    }

    @Override
    protected void registerConfigs(ConfigurationService service) {
        super.registerConfigs(service);
        this.mongoConfig = service.registerConfig(MongoConfig.class, "scp.database.mongo");
        this.leaderboardConfig = service.registerConfig(LeaderboardConfig.class, "scp.leaderboard");
        this.seasonConfig = service.registerConfig(SeasonConfig.class, "scp.season");
        this.targetEntityConfig = service.registerConfig(TargetEntityConfig.class, "scp.target");
        this.lobbyConfig = service.registerConfig(LobbyConfig.class, "scp.lobby");
        this.arenaConfig = service.registerConfig(MultiArenaConfig.class, "scp.arena");
        this.winRewardConfig = service.registerConfig(WinRewardConfig.class, "scp.reward.win");
    }

}
