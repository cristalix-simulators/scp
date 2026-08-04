package dev.matswuuu.sprukkit.event.packet;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.minecraft.server.v1_12_R1.Packet;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@SuppressWarnings("rawtypes")
public abstract class AbstractGamePlayerPacketEvent<T extends Packet>
        extends PlayerEvent implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T packet;

    @NonFinal
    boolean cancelled;

    public AbstractGamePlayerPacketEvent(Player player, T packet) {
        super(player);
        this.packet = packet;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
