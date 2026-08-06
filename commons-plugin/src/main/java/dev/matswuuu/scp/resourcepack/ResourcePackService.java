package dev.matswuuu.scp.resourcepack;

import dev.matswuuu.config.ConfigSupplier;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@Slf4j
public class ResourcePackService {

    private final ConfigSupplier<ResourcePackConfig> configSupplier;

    public ResourcePackService(ConfigSupplier<ResourcePackConfig> resourcePackConfig) {
        this.configSupplier = resourcePackConfig;
        init(resourcePackConfig.get());
        resourcePackConfig.onReload(this::init);
    }

    private void init(ResourcePackConfig config) {
        Bukkit.getOnlinePlayers().forEach(this::setResourcePack);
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
