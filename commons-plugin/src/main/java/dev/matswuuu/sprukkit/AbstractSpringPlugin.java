package dev.matswuuu.sprukkit;

import dev.matswuuu.sprukkit.initializer.CompoundClassLoader;
import dev.matswuuu.sprukkit.initializer.SprukkitInitializer;
import gg.cristalix.core.addon.DBlocks;
import gg.cristalix.core.addon.DMaterial;
import gg.cristalix.core.addon.DParticle;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;
import lombok.AccessLevel;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import ru.cristalix.core.CoreApi;

import java.util.List;
import java.util.logging.Level;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class AbstractSpringPlugin extends JavaPlugin implements Listener {

    public static final ScanResult SCAN_RESULT = new ClassGraph().enableAllInfo().scan();

    CoreInitializer<AbstractSpringPlugin> coreInitializer;

    @SneakyThrows
    @Override
    public void onEnable() {
        var compoundClassLoader = new CompoundClassLoader(
                List.of(classLoader, classLoader.getParent(), ClassLoader.getSystemClassLoader()));
        Thread.currentThread().setContextClassLoader(compoundClassLoader);

        if (!CoreApi.class.getClassLoader().toString().toLowerCase().contains("plugin")) {
            throw new IllegalStateException("Core is loaded not from plugin loader");
        }

        coreInitializer = new CoreInitializer<>();
        coreInitializer.initialize(this);
        new SprukkitInitializer().initialize(this, compoundClassLoader);
    }

    @Override
    public void onLoad() {
        try {
            DMaterial.initialize();
            DBlocks.initialize();
            DParticle.initialize();
        } catch (Throwable ex) {
            ex.printStackTrace();
            Bukkit.getLogger().log(Level.SEVERE, "Can't initialize new blocks support! Check your server jar");
        }
    }

    @Override
    public void onDisable() {
        coreInitializer.stop();
    }

}