package dev.matswuuu.sprukkit.wada.menu.tutorial.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.wada.menu.tutorial.command.TutorialMenuCommand;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

@ConditionalOnBean(name = "tutorialMenuCommand")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRightClickNpcTutorialMenuEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    TutorialMenuCommand menuCommand;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        var npc = event.getNpc();
        if (npc.hasMetadata("tutorial-menu")) {
            var player = event.getPlayer();
            menuCommand.execute(player);
        }
    }

}
