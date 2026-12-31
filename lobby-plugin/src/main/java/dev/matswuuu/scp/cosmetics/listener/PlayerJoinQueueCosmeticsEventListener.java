package dev.matswuuu.scp.cosmetics.listener;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.MetadataKey;
import dev.matswuuu.scp.queue.event.PlayerJoinQueueEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import ru.cristalix.core.GlobalSerializers;

public class PlayerJoinQueueCosmeticsEventListener implements Listener {

    @EventHandler
    public void onEvent(PlayerJoinQueueEvent event) {
        var player = event.getPlayer();
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        var metadata = event.getTransferMetadata();

        var cosmetics = gamePlayer.getCosmetics();
        var json = GlobalSerializers.toJson(cosmetics);
        metadata.put(MetadataKey.COSMETICS, json);
    }

}
