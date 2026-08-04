package dev.matswuuu.sprukkit.modtransfer;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.Packet;
import net.minecraft.server.v1_12_R1.PacketDataSerializer;
import net.minecraft.server.v1_12_R1.PacketPlayOutCustomPayload;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Класс, отвечающий за отправку данных с клиента на сервер
 * и прослушивание отправленного с сервера
 */
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ModTransferManager {

    private static ModTransferManager INSTANCE;

    Map<UUID, Map<String, List<PacketPlayOutCustomPayload>>> queue = new HashMap<>();
    Map<UUID, Set<String>> loadedMods = new HashMap<>();
    Map<UUID, Map<String, List<Object[]>>> bulkPackets = new ConcurrentHashMap<>();
    ByteBufHandlerService byteBufHandlerService;
    CooldownService cooldownService;

    @Autowired
    public ModTransferManager(ByteBufHandlerService byteBufHandlerService,
                              CooldownService cooldownService) {
        this.byteBufHandlerService = byteBufHandlerService;
        this.cooldownService = cooldownService;
        INSTANCE = this;
    }

    public static ModTransferManager get() {
        return INSTANCE;
    }

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void sendPackets() {
        for (var e : bulkPackets.entrySet()) {
            var player = Bukkit.getPlayer(e.getKey());
            if (player == null || !player.isOnline()) continue;

            var map = e.getValue();
            for (var e2 : map.entrySet()) {
                var channel = e2.getKey();
                var objectList = List.copyOf(e2.getValue());

                var byteBuf = new AdvancedByteBuf();
                byteBuf.writeInt(objectList.size());
                for (var objects : objectList) {
                    for (var object : objects) {
                        byteBufHandlerService.write(byteBuf, object);
                    }
                }

                send(channel, player, byteBuf);
            }
        }

        bulkPackets.clear();
    }

    /**
     * Добавляет игрока в очередь пакетов
     * @param playerId UUID игрока
     */
    public void addPlayerToQueue(UUID playerId) {
        queue.put(playerId, new HashMap<>());
        loadedMods.put(playerId, new HashSet<>());
    }

    /**
     * Удаляет игрока из очереди и отправляет задержанные пакеты
     * @param player Игрок
     * @param modNamespace namespace мода
     */
    public void removePlayerFromQueue(Player player, String modNamespace) {
        var uuid = player.getUniqueId();
        if (!queue.containsKey(uuid)) return;

        var map = queue.get(uuid);
        var packets = map.remove(modNamespace);

        if (map.isEmpty()) {
            queue.remove(uuid);
            loadedMods.remove(uuid);
        } else {
            loadedMods.get(uuid).add(modNamespace);
        }

        if (packets != null) {
            PlayerUtil.sendPacket(player, packets.toArray(Packet[]::new));
        }
    }

    private PacketPlayOutCustomPayload getPacket(String channel, Object... objects) {
        var byteBuf = new AdvancedByteBuf();
        for (var object : objects) {
            byteBufHandlerService.write(byteBuf, object);
        }
        return new PacketPlayOutCustomPayload(channel, new PacketDataSerializer(byteBuf.copy()));
    }

    public ModTransferManager send(String channel, Player player, Object... objects) {
        if (player == null) return this;

        var packet = getPacket(channel, objects);
        var uuid = player.getUniqueId();
        var namespace = channel.split(":")[0];

        if (queue.containsKey(uuid) && !loadedMods.get(uuid).contains(namespace)) {
            queue.get(uuid).computeIfAbsent(namespace, _ -> new ArrayList<>()).add(packet);
        } else {
            PlayerUtil.sendPacket(player, packet);
        }

        return this;
    }

    public ModTransferManager send(String channel, UUID playerId,
                                   Object... objects) {
        return send(channel, Bukkit.getPlayer(playerId), objects);
    }

    public ModTransferManager send(String channel, GamePlayer gamePlayer,
                                   Object... objects) {
        return send(channel, gamePlayer.getPlayer(), objects);
    }

    public ModTransferManager send(String channel, Collection<Player> players,
                                   Object... objects) {
        for (var player : players) {
            send(channel, player, objects);
        }
        return this;
    }

    public void sendLimited(String channel, Player player,
                            long time, TimeUnit timeUnit,
                            Object... objects) {
        var uniqueId = player.getUniqueId().toString();
        cooldownService.cacheExecute(uniqueId, channel, () -> {
            send(channel, player, objects);
        }, time, timeUnit);
    }

    public void sendLimited(String channel, UUID playerId,
                            long time, TimeUnit timeUnit,
                            Object... objects) {
        sendLimited(channel, Bukkit.getPlayer(playerId), time, timeUnit, objects);
    }

    public void sendLimited(String channel, GamePlayer gamePlayer,
                            long time, TimeUnit timeUnit,
                            Object... objects) {
        sendLimited(channel, gamePlayer.getPlayer(), time, timeUnit, objects);
    }

    public void sendBulk(String channel, UUID playerId, Object... objects) {
        var map = bulkPackets.computeIfAbsent(playerId, _ -> new HashMap<>());
        map.computeIfAbsent(channel, _ -> new ArrayList<>()).add(objects);
    }

    public void sendBulk(String channel, Player player, Object... objects) {
        sendBulk(channel, player.getUniqueId(), objects);
    }

    public void sendBulk(String channel, GamePlayer gamePlayer, Object... objects) {
        sendBulk(channel, gamePlayer.getId(), objects);
    }

    public ModTransferManager sendAll(String channel, Object... objects) {
        for (var player : Bukkit.getOnlinePlayers()) {
            send(channel, player, objects);
        }
        return this;
    }

    public ModTransferManager sendAll(String channel, World world, Object... objects) {
        for (var player : Bukkit.getOnlinePlayers())
            if (player.getWorld().equals(world)) send(channel, player, objects);
        return this;
    }

}
