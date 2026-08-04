package dev.matswuuu.sprukkit.event.packet;

import net.minecraft.server.v1_12_R1.Packet;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/**
 * Вызывается, когда пакет был отправлен с сервера
 */
@SuppressWarnings("rawtypes")
public class AsyncGamePlayerSendPacketEvent<T extends Packet> extends AbstractGamePlayerPacketEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    public AsyncGamePlayerSendPacketEvent(Player player, T packet) {
        super(player, packet);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
