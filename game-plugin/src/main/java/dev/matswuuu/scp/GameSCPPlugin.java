package dev.matswuuu.scp;

import dev.matswuuu.scp.config.GameConfigModule;
import dev.matswuuu.scp.jackson.ObjectMapperModule;
import dev.matswuuu.scp.util.WorldUtil;
import dev.matswuuu.scp.wada.WadaModule;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import tools.jackson.databind.ObjectMapper;

public class GameSCPPlugin extends SCPPlugin {

    @Override
    public void init() {
        ObjectMapperModule objectMapperModule = registerModule(new ObjectMapperModule())
                .configure(builder -> {
                });
        ObjectMapper objectMapper = objectMapperModule.buildMapper();

        GameConfigModule configModule = registerModule(new GameConfigModule(objectMapper));
        registerModule(new WadaModule(this));
        registerModule(new GameSCPModule(this, objectMapper, configModule));
    }

}