package dev.matswuuu.scp.lobby.cosmetics.listener;

import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.lobby.role.LobbyRoleService;
import dev.matswuuu.scp.plugin.util.MetadataKey;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.queue.event.PlayerJoinQueueEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.GlobalSerializers;

@Component
public class PlayerJoinQueueCosmeticsEventListener
        implements BukkitEventListener<PlayerJoinQueueEvent> {

    @Override
    public void onEvent(PlayerJoinQueueEvent event) {
        var player = event.getPlayer();
        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(player);
        var metadata = event.getTransferMetadata();

        var cosmetics = gamePlayer.getCosmetics();
        var json = GlobalSerializers.toJson(cosmetics);
        metadata.put(MetadataKey.COSMETICS, json);
    }

}
