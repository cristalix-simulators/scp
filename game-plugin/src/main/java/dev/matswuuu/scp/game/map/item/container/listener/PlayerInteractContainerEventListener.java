package dev.matswuuu.scp.game.map.item.container.listener;

import dev.matswuuu.scp.game.map.item.container.ContainerService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractContainerEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    ContainerService containerService;

    @Override
    public void onEvent(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        var block = event.getClickedBlock();
        if (block == null) return;

        var player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        containerService.handleInteract(scpPlayer, block);
    }

}
