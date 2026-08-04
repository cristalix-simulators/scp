package dev.matswuuu.sprukkit.wada.menu.battlepass.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.wada.menu.battlepass.commad.BattlePassMenuCommand;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

@ConditionalOnBean(name = "battlePassMenuCommand")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerNpcInteractBattlePassEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    BattlePassMenuCommand menuCommand;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        if (event.getNpc().hasMetadata("battle-pass")) {
            menuCommand.execute(event.getPlayer());
        }
    }

}
