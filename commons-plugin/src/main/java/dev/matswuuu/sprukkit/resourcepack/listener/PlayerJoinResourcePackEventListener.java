package dev.matswuuu.sprukkit.resourcepack.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.resourcepack.configuration.ResourcePackProperties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@EnableConfigurationProperties(ResourcePackProperties.class)
@ConditionalOnProperty("sprukkit.resource-pack.url")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinResourcePackEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    ResourcePackProperties properties;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var url = properties.getUrl();
        var hash = properties.getHash();

        if (properties.isAutoDownload() && url != null && hash != null) {
            player.setResourcePack(url, hash);
        }
    }

}
