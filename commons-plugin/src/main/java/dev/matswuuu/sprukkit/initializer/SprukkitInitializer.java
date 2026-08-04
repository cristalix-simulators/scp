package dev.matswuuu.sprukkit.initializer;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.annotation.SprukkitApplication;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import dev.matswuuu.sprukkit.configuration.PluginInitializedEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.springframework.boot.Banner;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.util.Assert;

import java.util.Arrays;

@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public final class SprukkitInitializer {

    @SneakyThrows
    public void initialize(AbstractSpringPlugin plugin, ClassLoader classLoader) {
        var resourceLoader = new DefaultResourceLoader(classLoader);
        var profiles = getProfiles();
        var propertiesReader = new PropertiesReader(resourceLoader, Arrays.stream(profiles).toList());

        var annotation = plugin.getClass().getAnnotation(SprukkitApplication.class);
        var context = new SpringApplicationBuilder(resourceLoader, annotation.value())
                .bannerMode(Banner.Mode.OFF)
                .properties(propertiesReader.getProperties())
                .profiles(profiles)
                .initializers(c -> {
                    var beanFactory = c.getBeanFactory();
                    beanFactory.registerSingleton("sprukkitPlugin", plugin);
                    beanFactory.registerSingleton("propertiesReader", propertiesReader);
                })
                .run();

        context.publishEvent(new PluginInitializedEvent(plugin));
        MinecraftServer.SERVER.handlersOnShutdown.add(() -> {
            Assert.notNull(context, "Sprukkit plugin has not been properly initialized.");
            context.close();
        });
    }

    private String[] getProfiles() {
        var profiles = System.getenv("SPRING_PROFILES_ACTIVE");
        return profiles == null ? new String[0] : profiles.split(",");
    }

}
