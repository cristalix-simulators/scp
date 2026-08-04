package dev.matswuuu.sprukkit.wada.menu.top.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.wada.menu.top.command.TopMenuCommand;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

@ConditionalOnBean(name = "topMenuCommand")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerFlexibleNpcInteractTopMenuEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    TopMenuCommand topMenuCommand;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (npc.hasMetadata("top-menu")) {
            var player = event.getPlayer();
            topMenuCommand.execute(player);
        }
    }

}
