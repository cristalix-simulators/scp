package dev.matswuuu.multiarena.configuration;

import dev.matswuuu.config.bukkit.itemstack.ItemStackProperties;
import dev.matswuuu.scp.queue.banner.config.QueueBannerProperties;
import dev.matswuuu.scp.queue.hud.config.QueueHudProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Map;
import java.util.Set;

@Data
public class LobbyConfig {

    @NotEmpty
    private Set<QueueBannerProperties> banners;
    @NotEmpty
    private Map<String, Map<String, QueueHudProperties>> hud;
    @NotEmpty
    private Map<Integer, ItemStackProperties> items;
    private int defaultSlot = 0;
    @Min(0)
    @Max(1)
    private float speed;

}
