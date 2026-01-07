package dev.matswuuu.scp.player.listener;

import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.StaminaService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerMoveEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerMoveStaminaEventListener
        implements BukkitEventListener<PlayerMoveEvent> {

    StaminaService staminaService;

    @Override
    public void onEvent(PlayerMoveEvent event) {
        var player = event.getPlayer();
        if (!player.isSprinting()) return;

        var from = event.getFrom();
        var to = event.getTo();
        if (from.getBlockX() == to.getBlockX() &&
                from.getBlockY() == to.getBlockY() &&
                from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        if (!scpPlayer.isAlive()) return;

        staminaService.retrieveStamina(scpPlayer, 2);
    }

}
