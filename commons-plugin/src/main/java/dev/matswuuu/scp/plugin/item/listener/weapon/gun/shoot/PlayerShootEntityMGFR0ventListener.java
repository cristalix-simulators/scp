package dev.matswuuu.scp.plugin.item.listener.weapon.gun.shoot;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.item.event.item.weapon.PlayerShootEntityEvent;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerShootEntityMGFR0ventListener
        implements BukkitEventListener<PlayerShootEntityEvent> {

    SessionPlayerService playerService;

    @Override
    public void onEvent(PlayerShootEntityEvent event) {
        var gun = event.getGun();
        if (!NBTUtils.getString(gun, SCPNBT.NAME).equals("fr-mg-0")) return;

        if (!(event.getTarget() instanceof Player targetPlayer)) {
            var nbtKey = "mg-fr-0-%s-damage".formatted(GameClass.CHAOS);
            var damage = NBTUtils.getInt(gun, nbtKey);
            event.setDamage(damage);
            return;
        }

        var target = playerService.getSessionPlayer(targetPlayer);
        var nbtKey = "mg-fr-0-%s-damage".formatted(target.getRole().getGroup());
        var damage = NBTUtils.getInt(gun, nbtKey);
        event.setDamage(damage);
    }

}
