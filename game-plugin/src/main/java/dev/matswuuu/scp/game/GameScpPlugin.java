package dev.matswuuu.scp.game;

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
import org.bukkit.craftbukkit.Main;
import org.bukkit.craftbukkit.v1_12_R1.util.UnsafeList;
import org.spigotmc.SpigotConfig;

@SprukkitApplication(GameScpApplication.class)
public class GameScpPlugin extends AbstractSpringPlugin {

    @SneakyThrows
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
        DefaultChunkData.chunkLight = new FixedChunkLight((byte) -1);
        Chunk.DISABLE_LIGHT_PROCESSING = true;
        PaperConfig.disableChunkLight = true;
        DefaultChunkData.biome = new EmptyChunkBiome();
        PaperConfig.suggestPlayersWhenNullTabCompletions = false;
        ((AttributeRanged) GenericAttributes.maxHealth).b = Double.MAX_VALUE;
        SpigotConfig.maxHealth = Double.MAX_VALUE;
        MinecraftServer.DISABLE_TIME_UPDATE = true;
        var propertyManager = DedicatedServer.SERVER.getPropertyManager();
        // Disabling spawn protection, so players without op could be able
        // to call PlayerInteractEvent when right click block with no item
        propertyManager.setProperty("spawn-protection", 0);
    }

}