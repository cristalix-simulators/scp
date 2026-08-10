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

    public PlayerCanRejoinEventListener(ISocketClient socketClient, ITransferService transferService) {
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
                showReconnect(player, packet, transferService);
            }
        });
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerCanRejoinPackage packet = pendingRejoins.getIfPresent(player.getUniqueId());
        if (packet == null) return;
        showReconnect(player, packet, ITransferService.get());
    }

    private void showReconnect(Player player, PlayerCanRejoinPackage packet, ITransferService transferService) {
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
                        var metadata = Map.of("arenaId", packet.getArenaId().toString());
                        transferService.transfer(player.getUniqueId(), RealmId.of(packet.getRealmId()), metadata);
                    }
                })
                .focused(false)
                .animation(true)
                .closeOnEscape(false)
                .enableConfirmButton(true)
                .build();
        Wada.get().getReconnectManager().show(reconnect, player);
    }

}