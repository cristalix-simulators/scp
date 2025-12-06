package dev.matswuuu.scp;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.annotation.SprukkitApplication;
import lombok.SneakyThrows;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.biome.EmptyChunkBiome;
import net.cristalix.paper.light.FixedChunkLight;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Bukkit;
import org.spigotmc.AsyncCatcher;
import org.spigotmc.SpigotConfig;

@SprukkitApplication(MapScpApplication.class)
public class MapScpPlugin extends AbstractSpringPlugin {

    @Override
    public void onLoad() {
        super.onLoad();
        ItemNbtDataFixer.DISABLE_LACH_CRASH_FIX = true;
        EntityHuman.DISABLE_ATTACK_CRIT = true;
        EntityHuman.DISABLE_ATTACK_SWEEP = true;
        AdvancementDataWorld.REGISTRY.a();
        PaperConfig.savePlayerData = false;
        SpigotConfig.logCommands = false;
        Bukkit.getServer().clearRecipes();
        World.DISABLE_BLOCK_PHYSICS = true;
        World.ENTITY_TICK_PERIOD = true;
        DefaultChunkData.chunkLight = new FixedChunkLight((byte) -1);
        Chunk.DISABLE_LIGHT_PROCESSING = true;
        PaperConfig.disableChunkLight = true;
        DefaultChunkData.biome = new EmptyChunkBiome();
        PaperConfig.suggestPlayersWhenNullTabCompletions = false;
        ((AttributeRanged) GenericAttributes.maxHealth).b = Double.MAX_VALUE;
        SpigotConfig.maxHealth = Double.MAX_VALUE;
        MinecraftServer.DISABLE_TIME_UPDATE = true;
        System.setProperty("disable.watchdog", "true");
    }

    @Override
    public void onEnable() {
        super.onEnable();
        PaperConfig.enableWorldSave = true;
    }

}