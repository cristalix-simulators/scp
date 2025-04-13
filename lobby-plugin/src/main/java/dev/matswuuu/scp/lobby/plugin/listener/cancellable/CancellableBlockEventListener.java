package dev.matswuuu.scp.lobby.plugin.listener.cancellable;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.annotation.condition.ConditionalOnArenaMode;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.display.BukkitDisplayService;

@ConditionalOnArenaMode
@Component
public class CancellableBlockEventListener<T extends BlockEvent & Cancellable>
        implements BukkitEventListener<T> {

    @Override
    public void onEvent(T event) {
//        event.setCancelled(true);
    }

}
