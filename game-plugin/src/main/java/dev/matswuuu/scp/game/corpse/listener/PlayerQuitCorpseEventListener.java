package dev.matswuuu.scp.game.corpse.listener;

import dev.matswuuu.scp.game.corpse.CorpseService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerQuitCorpseEventListener
        implements BukkitEventListener<PlayerQuitEvent> {

    CorpseService corpseService;

    @Override
    public void onEvent(PlayerQuitEvent event) {
        var player = event.getPlayer();
        corpseService.removeCorpse(player);
    }

}
