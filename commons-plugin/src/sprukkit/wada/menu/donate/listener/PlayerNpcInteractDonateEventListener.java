package dev.matswuuu.sprukkit.wada.menu.donate.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.wada.menu.donate.commad.DonateMenuCommand;
import gg.cristalix.wada.common.mouse.MouseButton;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

@ConditionalOnBean(name = "donateMenuCommand")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerNpcInteractDonateEventListener
        implements BukkitEventListener<PlayerFlexibleNpcInteractEvent> {

    DonateMenuCommand menuCommand;

    @Override
    public void onEvent(PlayerFlexibleNpcInteractEvent event) {
        if (event.getMouseButton() != MouseButton.RIGHT) return;

        if (event.getNpc().hasMetadata("donate-screen")) {
            menuCommand.execute(event.getPlayer());
        }
    }

}
