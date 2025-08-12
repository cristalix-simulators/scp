package dev.matswuuu.scp.game.item.camouflage.listener;

import dev.matswuuu.scp.game.item.camouflage.CamouflageManager;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDamageCamouflageDisableEventListener<T extends EntityDamageEvent>
        implements BukkitEventListener<T> {

    SessionPlayerService playerService;
    CamouflageManager camouflageManager;

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public boolean isIgnoringCancelled() {
        return true;
    }

    @Override
    public void onEvent(T event) {
        if (!(event.getEntity() instanceof Player player)) return;
        var scpPlayer = playerService.getSessionPlayer(player);
        camouflageManager.disable(scpPlayer);
    }

}
