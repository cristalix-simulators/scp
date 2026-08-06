package dev.matswuuu.sprukkit.packet;

import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerReceivePacketEvent;
import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

/**
 * Класс для прослушивания MC-пакетов
 */
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PacketHandler {

    @SuppressWarnings({"rawtypes"})
    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var pipeline = PlayerUtil.getConnection(player).networkManager.channel.pipeline();

        var id = "entity-" + player.getName();
        if (pipeline.get(id) != null) return;

        pipeline.addAfter("encoder", id, new ChannelDuplexHandler() {
            @Override
            public void channelRead(ChannelHandlerContext channelHandlerContext, Object packet) throws Exception {
                var event = new AsyncGamePlayerReceivePacketEvent<>(player, (Packet) packet);
                event.callEvent();
                if (!event.isCancelled()) super.channelRead(channelHandlerContext, packet);
            }

            @Override
            public void write(ChannelHandlerContext channelHandlerContext, Object packet, ChannelPromise channelPromise) throws Exception {
                var event = new AsyncGamePlayerSendPacketEvent<>(player, (Packet) packet);
                event.callEvent();
                if (!event.isCancelled()) super.write(channelHandlerContext, packet, channelPromise);
            }
        });
    }

}
