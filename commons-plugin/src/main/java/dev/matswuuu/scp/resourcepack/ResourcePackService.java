package dev.matswuuu.scp.resourcepack;

import dev.matswuuu.config.ConfigSupplier;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.ExecutorService;

@Slf4j
public class ResourcePackService {

    private final ExecutorService executor;
    private final ConfigSupplier<ResourcePackConfig> configSupplier;

    public ResourcePackService(ExecutorService executor,
                               ConfigSupplier<ResourcePackConfig> resourcePackConfig) {
        this.executor = executor;
        this.configSupplier = resourcePackConfig;
        init(resourcePackConfig.get());
        resourcePackConfig.onReload(this::init);
    }

    private void init(ResourcePackConfig config) {
        executor.submit(() -> {
            String url = config.getUrl();
            if (StringUtils.isBlank(url)) return;

            log.info("Downloading resource pack from {}", url);
            try (var stream = URI.create(url).toURL().openStream()) {
                config.setHash(DigestUtils.sha1Hex(stream));
            } catch (IOException e) {
                throw new RuntimeException("Failed to get resource pack hash", e);
            }

            MinecraftServer.SERVER.postToMainThread(() ->
                    Bukkit.getOnlinePlayers().forEach(this::setResourcePack));
        });
    }

    public void setResourcePack(Player player) {
        ResourcePackConfig config = configSupplier.get();
        String url = config.getUrl();
        String hash = config.getHash();
        if (url == null || hash  == null) {
            log.warn("Resource pack url is not set");
            return;
        }
        player.setResourcePack(url, hash);
    }

}
