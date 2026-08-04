package dev.matswuuu.sprukkit.message;

import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.exception.MessageDeserializationException;
import dev.matswuuu.sprukkit.message.exception.MessageSerializationException;
import dev.matswuuu.sprukkit.message.serializer.MessageSerializer;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import dev.xdark.feder.NetUtil;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private static final int MAX_PACKET_SIZE = 1048576 / 2;

    Map<UUID, Map<String, BulkPayloadData>> bulkPayloadMap = new HashMap<>();
    Object bulkLock = new Object();

    Set<MessageSerializer> serializers;
    Set<MessageDeserializer> deserializers;

    @Scheduled(fixedRate = BulkProperties.MIN_PERIOD)
    public void sendBulk() {
        synchronized (bulkLock) {
            var current = System.currentTimeMillis();
            var iterator = bulkPayloadMap.entrySet().iterator();

            while (iterator.hasNext()) {
                var entry = iterator.next();
                var player = Bukkit.getPlayer(entry.getKey());
                if (player == null) {
                    iterator.remove();
                    continue;
                }

                var channelIterator = entry.getValue().entrySet().iterator();
                while (channelIterator.hasNext()) {
                    var channelEntry = channelIterator.next();
                    var channel = channelEntry.getKey();
                    var bulkData = channelEntry.getValue();
                    if (bulkData.getSendTime() > current) continue;

                    try {
                        sendBulk(player, channel, bulkData);
                    } catch (Throwable e) {
                        log.error("Error while sending bulk data for player {} in channel {}",
                                player.getUniqueId(), channel, e);
                    }
                    channelIterator.remove();
                }

                if (entry.getValue().isEmpty()) {
                    iterator.remove();
                }
            }
        }
    }

    private byte[] serialize(Object value, MessageSerializer serializer) {
        try {
            return serializer.serialize(value);
        } catch (MessageSerializationException e) {
            log.error("Failed to serialize message for object {}", value, e);
            throw new RuntimeException(e);
        }
    }

    private MessageSerializer getSerializer(Object value) {
        for (var serializer : serializers) {
            if (serializer.canSerialize(value)) return serializer;
        }
        throw new RuntimeException("No serializer found for %s".formatted(value.getClass()));
    }

    private MessageSerializer getTargetSerializer(Class<? extends MessageSerializer> targetSerializer) {
        for (var serializer : serializers) {
            if (serializer.getClass() == targetSerializer) return serializer;
        }
        throw new RuntimeException("Serializer %s not found".formatted(targetSerializer));
    }

    private void send(Player player, String channel, PacketDataSerializer dataSerializer) {
        var packet = new PacketPlayOutCustomPayload(channel, dataSerializer);
        PlayerUtil.sendPacket(player, packet);
    }

    private void send(Player player, String channel, byte[] data) {
        var parts = new ArrayList<PacketDataSerializer>();
        int totalSize = 0;

        if (data.length == 0) {
            parts.add(new PacketDataSerializer(Unpooled.EMPTY_BUFFER));
        } else {
            totalSize = data.length;

            int offset = 0;
            while (offset < totalSize) {
                int size = Math.min(MAX_PACKET_SIZE, data.length - offset);
                byte[] chunk = new byte[size];
                System.arraycopy(data, offset, chunk, 0, size);
                parts.add(new PacketDataSerializer(Unpooled.wrappedBuffer(chunk)));
                offset += size;
            }
        }

        int totalPackets = parts.size();
        if (totalPackets > 1) {
            var buffer = new AdvancedByteBuf()
                    .writeString("SPLIT=true")
                    .writeInt(totalSize);
            send(player, channel, new PacketDataSerializer(buffer));
        }

        for (var dataSerializer : parts) {
            send(player, channel, dataSerializer);
        }
    }

    @Override
    public void send(@NotNull Player player,
                     @NotNull String channel,
                     @Nullable Object value) {
        var serializer = getSerializer(value);
        var data = serialize(value, serializer);
        send(player, channel, data);
    }

    @Override
    public void send(@NotNull Player player,
                     @NotNull String channel,
                     @Nullable Object value,
                     @NotNull Class<? extends MessageSerializer> targetSerializer) {
        var serializer = getTargetSerializer(targetSerializer);
        var data = serialize(value, serializer);
        send(player, channel, data);
    }

    @Override
    public void send(@NotNull Iterable<? extends Player> players,
                     @NotNull String channel,
                     @Nullable Object value,
                     @NotNull Class<? extends MessageSerializer> targetSerializer) {
        var serializer = getTargetSerializer(targetSerializer);
        var data = serialize(value, serializer);
        for (var player : players) {
            send(player, channel, data);
        }
    }

    @Override
    public void send(@NotNull Iterable<? extends Player> players,
                     @NotNull String channel,
                     @Nullable Object value) {
        var serializer = getSerializer(value);
        var data = serialize(value, serializer);
        for (var player : players) {
            send(player, channel, data);
        }
    }

    private void sendBulk(@NotNull Player player,
                          @NotNull String channel,
                          @NotNull BulkPayloadData bulkData) {
        var payloads = bulkData.getPayloads();

        var buffer = Unpooled.buffer();
        NetUtil.writeUtf8("BULK=true", buffer);
        buffer.writeInt(payloads.size());
        for (var payload : payloads) {
            buffer.writeBytes(payload);
        }

        var packetDataSerializer = new PacketDataSerializer(buffer);
        var packet = new PacketPlayOutCustomPayload(channel, packetDataSerializer);
        PlayerUtil.sendPacket(player, packet);
    }

    private void addBulkPayload(@NotNull Player player,
                                @NotNull String channel,
                                @Nullable Object value,
                                @NotNull BulkProperties bulkProperties,
                                @NotNull MessageSerializer serializer) {
        synchronized (bulkLock) {
            var playerId = player.getUniqueId();
            var channelMap = bulkPayloadMap.computeIfAbsent(playerId, _ -> new HashMap<>());
            var bulkData = channelMap.computeIfAbsent(channel, _ -> new BulkPayloadData(bulkProperties));

            var bytes = serialize(value, serializer);
            bulkData.addPayload(bytes);
        }
    }

    @Override
    public void sendBulk(@NotNull Player player,
                         @NotNull String channel,
                         @Nullable Object value,
                         @NotNull BulkProperties bulkProperties) {
        var serializer = getSerializer(value);
        addBulkPayload(player, channel, value, bulkProperties, serializer);
    }

    @Override
    public void sendBulk(@NotNull Player player,
                         @NotNull String channel,
                         @Nullable Object value,
                         @NotNull Class<? extends MessageSerializer> targetSerializer,
                         @NotNull BulkProperties bulkProperties) {
        var serializer = getTargetSerializer(targetSerializer);
        addBulkPayload(player, channel, value, bulkProperties, serializer);
    }

    @Override
    public <T> @NotNull T parseMessage(@NotNull AdvancedByteBuf buffer,
                                       @NotNull Class<T> type) throws MessageDeserializationException {
        for (var deserializer : deserializers) {
            if (!deserializer.canDeserialize(type)) continue;
            return deserializer.deserialize(buffer, type);
        }

        throw new MessageDeserializationException(
                new RuntimeException("No deserializer found for %s".formatted(type)));
    }

    @Override
    public <T> @NotNull T parseMessage(@NotNull AdvancedByteBuf buffer,
                                       @NotNull Class<? extends MessageDeserializer> deserializerClass,
                                       @NotNull Class<T> type) throws MessageDeserializationException {
        for (var deserializer : deserializers) {
            if (deserializer.getClass() == deserializerClass) {
                return deserializer.deserialize(buffer, type);
            }
        }

        throw new MessageDeserializationException(
                new RuntimeException("No deserializer found for %s".formatted(type)));
    }

}
