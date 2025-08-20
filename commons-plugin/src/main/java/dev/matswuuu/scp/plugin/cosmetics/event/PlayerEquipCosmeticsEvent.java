package dev.matswuuu.scp.plugin.cosmetics.event;

import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerEquipCosmeticsEvent extends PlayerEvent {

    private static  final HandlerList handlers = new HandlerList();

    @NotNull
    CosmeticsItem item;
    @NotNull
    CosmeticsType type;
    @NotNull
    CosmeticsProperties properties;

    public PlayerEquipCosmeticsEvent(Player player,
                                     @NotNull CosmeticsItem item,
                                     @NotNull CosmeticsType type,
                                     @NotNull CosmeticsProperties properties) {
        super(player);
        this.item = item;
        this.type = type;
        this.properties = properties;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    @SuppressWarnings("unchecked")
    public <T extends CosmeticsProperties> T getProperties() {
        return (T) properties;
    }

}
