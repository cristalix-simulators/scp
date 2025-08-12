package dev.matswuuu.scp.lobby;

import com.destroystokyo.paper.PaperConfig;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.annotation.SprukkitApplication;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.AttributeRanged;
import net.minecraft.server.v1_12_R1.GenericAttributes;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import net.minecraft.server.v1_12_R1.RedirectStream;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.io.IoBuilder;
import org.apache.logging.log4j.io.LoggerOutputStream;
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
        ((AttributeRanged) GenericAttributes.maxHealth).b = Double.MAX_VALUE;
        SpigotConfig.maxHealth = Double.MAX_VALUE;
        MinecraftServer.DISABLE_TIME_UPDATE = true;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        WorldUtil.disableWorld("world");
    }

}