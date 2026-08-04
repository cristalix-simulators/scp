package dev.matswuuu.sprukkit.command.base.debug;

import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerReceivePacketEvent;
import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketPlayInCustomPayload;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DebugManager {

    private static final String DEBUG_PREFIX = "[%02d:%02d:%02d DEBUG] ";

    Map<String, UUID> active = new HashMap<>();

    public boolean isActive(String name) {
        return active.containsKey(name);
    }

    public void addActive(CommandSender sender, Player player) {
        active.put(sender.getName(), player.getUniqueId());
    }

    private Collection<? extends CommandSender> getListeners(UUID playerId) {
        return active.entrySet().stream()
                .filter(e -> e.getValue().equals(playerId))
                .map(e -> {
                    var senderName = e.getKey();
                    return senderName.equals("CONSOLE") ?
                            Bukkit.getConsoleSender() : Bukkit.getPlayerExact(senderName);
                })
                .toList();
    }

    @GenericEventHandler
    public void onGamePlayerReceivePacket(AsyncGamePlayerReceivePacketEvent<PacketPlayInCustomPayload> event) {
        var packet = event.getPacket();
        var channel = packet.a;
        var buffer = packet.b;
        if (buffer == null) return;
        var bytes = buffer.asReadOnly().readableBytes();

        for (var sender : getListeners(event.getPlayer().getUniqueId()))
            sender.sendMessage(getDebugMessage("client -> server", channel, bytes));
    }

    @GenericEventHandler
    public void onGamePlayerSendPacket(AsyncGamePlayerSendPacketEvent<PacketPlayOutCustomPayload> event) {
        var packet = event.getPacket();
        var channel = packet.a;
        var buffer = packet.b;
        if (buffer == null) return;
        var bytes = buffer.asReadOnly().readableBytes();

        for (var sender : getListeners(event.getPlayer().getUniqueId()))
            sender.sendMessage(getDebugMessage("client -> server", channel, bytes));
    }

    public void remove(String name) {
        active.remove(name);
    }

    private String getDebugMessage(String fromTo, String channel, int bytes) {
        var message = DEBUG_PREFIX + "%s: %s - %d bytes.";
        var now = LocalDateTime.now();
        return message.formatted(now.getHour(), now.getMinute(), now.getSecond(), fromTo, channel, bytes);
    }

}
