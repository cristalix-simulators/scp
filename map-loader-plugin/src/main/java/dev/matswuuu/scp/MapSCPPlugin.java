package dev.matswuuu.scp;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.scp.config.MapGeneratorConfigModule;
import dev.matswuuu.scp.jackson.ObjectMapperModule;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.biome.EmptyChunkBiome;
import net.cristalix.paper.light.FixedChunkLight;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.spigotmc.AsyncCatcher;
import org.spigotmc.SpigotConfig;
import ru.cristalix.core.map.MapService;

import java.io.File;

public class MapSCPPlugin extends SCPPlugin {

    @Override
    public void init() {
        System.setProperty("disable.watchdog", "true");
        PaperConfig.enableWorldSave = true;
        MinecraftServer.SERVER.serverAutoSave = false;
        MinecraftServer.SERVER.autosavePeriod = 0;

        var objectMapper = registerModule(new ObjectMapperModule()).buildMapper();
        var configModule = registerModule(new MapGeneratorConfigModule(objectMapper));
        new RootSCPMapService(objectMapper, new MapService(), this, configModule.getMapGeneratorConfig().get());
    }

}