package dev.matswuuu.scp;

import dev.matswuuu.scp.jackson.ObjectMapperModule;
import dev.matswuuu.scp.config.LobbyConfigModule;
import dev.matswuuu.scp.database.MongoModule;
import dev.matswuuu.scp.util.WorldUtil;
import dev.matswuuu.scp.wada.WadaModule;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import tools.jackson.databind.ObjectMapper;

public class LobbySCPPlugin extends SCPPlugin {

    @Override
    public void init() {
        ObjectMapperModule objectMapperModule = registerModule(new ObjectMapperModule())
                .configure(builder -> {
                });
        ObjectMapper objectMapper = objectMapperModule.buildMapper();

        LobbyConfigModule configModule = registerModule(new LobbyConfigModule(objectMapper));
        MongoModule mongoModule = registerModule(new MongoModule(this, objectMapper, configModule.getMongoConfig()));
        registerModule(new WadaModule(this));
        registerModule(new LobbySCPModule(this, objectMapper, configModule, mongoModule));

        Bukkit.setDefaultGameMode(GameMode.ADVENTURE);
        WorldUtil.disableWorld("world");
    }

}