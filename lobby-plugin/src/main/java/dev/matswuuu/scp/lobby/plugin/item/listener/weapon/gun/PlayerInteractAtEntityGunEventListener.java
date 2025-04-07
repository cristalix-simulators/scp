package dev.matswuuu.scp.lobby.plugin.item.listener.weapon.gun;

import dev.matswuuu.scp.item.Gun;
import dev.matswuuu.scp.lobby.plugin.Costyl;
import dev.matswuuu.scp.lobby.plugin.item.service.weapon.gun.GunService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractAtEntityGunEventListener
        implements BukkitEventListener<PlayerInteractAtEntityEvent> {

    GunService gunService;

    @Override
    public void onEvent(PlayerInteractAtEntityEvent event) {
        var player = event.getPlayer();
        if (gunService.hasGun(player)) {
            gunService.shoot(Costyl.players.get(player.getUniqueId()));
        }
    }

}
