package dev.matswuuu.scp.lobby;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.annotation.SprukkitApplication;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import net.cristalix.paper.DefaultChunkData;
import net.cristalix.paper.biome.EmptyChunkBiome;
import net.cristalix.paper.light.FixedChunkLight;
import net.diamondden.fix.ItemNbtDataFixer;
import net.minecraft.server.v1_12_R1.*;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.io.IoBuilder;
import org.apache.logging.log4j.io.LoggerOutputStream;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.plugin.SimplePluginManager;
import org.spigotmc.SpigotConfig;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

@SprukkitApplication(LobbyScpApplication.class)
public class LobbyScpPlugin extends AbstractSpringPlugin {

    @Override
    public void onLoad() {
        super.onLoad();
        ItemNbtDataFixer.DISABLE_LACH_CRASH_FIX = true;
        EntityHuman.DISABLE_ATTACK_CRIT = true;
        EntityHuman.DISABLE_ATTACK_SWEEP = true;
        AdvancementDataWorld.REGISTRY.a();
        PaperConfig.savePlayerData = false;
        Bukkit.getServer().clearRecipes();
        World.DISABLE_BLOCK_PHYSICS = true;
        DefaultChunkData.chunkLight = new FixedChunkLight((byte) -1);
        Chunk.DISABLE_LIGHT_PROCESSING = true;
        PaperConfig.disableChunkLight = true;
        DefaultChunkData.biome = new EmptyChunkBiome();
        PaperConfig.suggestPlayersWhenNullTabCompletions = false;
        ((AttributeRanged) GenericAttributes.maxHealth).b = Double.MAX_VALUE;
        SpigotConfig.maxHealth = Double.MAX_VALUE;
        MinecraftServer.DISABLE_TIME_UPDATE = true;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        Bukkit.setDefaultGameMode(GameMode.ADVENTURE);
        WorldUtil.disableWorld("world");
    }

}