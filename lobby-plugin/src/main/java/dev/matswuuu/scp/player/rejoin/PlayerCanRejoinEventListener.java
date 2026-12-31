package dev.matswuuu.scp.player.rejoin;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.scp.player.packet.PlayerCanRejoinPackage;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.reconnect.data.Reconnect;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPostJoinEvent;
import ru.cristalix.core.network.Capability;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.RealmId;
import ru.cristalix.core.transfer.ITransferService;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
public class PlayerCanRejoinEventListener implements Listener {

    private final Cache<UUID, PlayerCanRejoinPackage> pendingRejoins = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();
    private final ITransferService transferService;

    public PlayerCanRejoinEventListener(ISocketClient socketClient,
                                        ITransferService transferService) {
        this.transferService = transferService;

        socketClient.registerCapabilities(
                Capability.builder()
                        .className(PlayerCanRejoinPackage.class.getName())
                        .notification(true)
                        .build()
        );
        socketClient.addListener(PlayerCanRejoinPackage.class, (realmId, packet) -> {
            pendingRejoins.put(packet.getPlayerId(), packet);
            Player player = Bukkit.getPlayer(packet.getPlayerId());
            if (player != null && player.isOnline()) {
                showReconnect(player, packet);
            }
        });
    }

    @EventHandler
    public void onPlayerJoin(PlayerPostJoinEvent event) {
        Player player = event.getPlayer();
        PlayerCanRejoinPackage packet = getPendingRejoin(player.getUniqueId());
        if (packet == null) return;
        showReconnect(player, packet);
    }

    private void showReconnect(Player player, PlayerCanRejoinPackage packet) {
        long remaining = packet.getUntilTime() - System.currentTimeMillis();
        if (remaining <= 0) {
            pendingRejoins.invalidate(player.getUniqueId());
            return;
        }

        var reconnect = Reconnect.builder()
                .timeOut(remaining / 1000D)
                .message("Вы вышли из игры. Вернуться к матчу?")
                .confirmButtonText("Вернуться")
                .cancelButtonText("Отмена")
                .onPlayerChoice(confirmed -> {
                    pendingRejoins.invalidate(player.getUniqueId());
                    if (confirmed) {
                        reconnect(player, packet);
                    }
                })
                .verticalPosition(-96)
                .focused(false)
                .animation(true)
                .closeOnEscape(false)
                .enableConfirmButton(true)
                .build();
        Wada.get().getReconnectManager().show(reconnect, player);
    }

    public PlayerCanRejoinPackage getPendingRejoin(UUID playerId) {
        PlayerCanRejoinPackage packet = pendingRejoins.getIfPresent(playerId);
        if (packet == null) return null;
        if (packet.getUntilTime() - System.currentTimeMillis() <= 0) {
            pendingRejoins.invalidate(playerId);
            return null;
        }
        return packet;
    }

    public void reconnect(Player player) {
        PlayerCanRejoinPackage packet = getPendingRejoin(player.getUniqueId());
        if (packet == null) return;
        reconnect(player, packet);
    }

    private void reconnect(Player player, PlayerCanRejoinPackage packet) {
        pendingRejoins.invalidate(player.getUniqueId());
        Wada.get().getReconnectManager().remove(player);
        var metadata = Map.of("arenaId", packet.getArenaId().toString());
        transferService.transfer(player.getUniqueId(), RealmId.of(packet.getRealmId()), metadata);
    }

}