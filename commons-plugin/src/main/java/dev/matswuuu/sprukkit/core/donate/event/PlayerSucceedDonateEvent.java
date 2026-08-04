package dev.matswuuu.sprukkit.core.donate.event;

import dev.matswuuu.sprukkit.core.donate.configuration.DonateItemProperties;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerSucceedDonateEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    DonateItemProperties itemProperties;
    String itemKey;
    int amount;

    public PlayerSucceedDonateEvent(Player who,
                                    DonateItemProperties itemProperties,
                                    String itemKey,
                                    int amount) {
        super(who);
        this.itemProperties = itemProperties;
        this.itemKey = itemKey;
        this.amount = amount;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}