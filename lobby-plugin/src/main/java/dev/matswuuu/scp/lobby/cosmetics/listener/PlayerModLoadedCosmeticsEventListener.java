package dev.matswuuu.scp.lobby.cosmetics.listener;

import dev.matswuuu.scp.plugin.cosmetics.CosmeticsService;
import dev.matswuuu.scp.lobby.player.data.SCPGamePlayer;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.event.player.PlayerModLoadedEvent;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
@RequiredArgsConstructor
public class PlayerModLoadedCosmeticsEventListener
        implements BukkitEventListener<PlayerModLoadedEvent> {

    CosmeticsService cosmeticsService;

    @Override
    public void onEvent(PlayerModLoadedEvent event) {
        if (!event.getNamespace().equals(SCPChannel.NAMESPACE)) return;

        var gamePlayer = GamePlayerUtil.<SCPGamePlayer>getGamePlayer(event.getPlayer());
        var selected = gamePlayer.getCosmetics().getSelected();
        for (var itemName : selected.values()) {
            cosmeticsService.equipItem(gamePlayer, itemName);
        }
    }

}
