package dev.matswuuu.scp.game.role.reborn.listener;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.game.role.reborn.RebornService;
import dev.matswuuu.scp.plugin.damage.event.PlayerDamageTargetEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDamageTargetRebornEventListener
        implements BukkitEventListener<PlayerDamageTargetEvent> {

    RebornService rebornService;

    @Override
    public void onEvent(PlayerDamageTargetEvent event) {
        var target = event.getTargetPlayer();
        var damage = event.getDamage();

        if (target.getRole().getGroup().equals(GameClass.SCP)) {
            rebornService.increaseSCPDamageProbability(target, damage);
        }
    }

}
