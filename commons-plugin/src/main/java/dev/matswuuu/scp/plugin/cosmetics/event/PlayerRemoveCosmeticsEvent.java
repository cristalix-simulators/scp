package dev.matswuuu.scp.plugin.cosmetics.event;

import dev.matswuuu.scp.cosmetics.CosmeticsItem;
import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerRemoveCosmeticsEvent extends PlayerEvent {

    private static  final HandlerList handlers = new HandlerList();

    @NotNull
    CosmeticsType type;

    public PlayerRemoveCosmeticsEvent(Player player,
                                      @NotNull CosmeticsType type) {
        super(player);
        this.type = type;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
