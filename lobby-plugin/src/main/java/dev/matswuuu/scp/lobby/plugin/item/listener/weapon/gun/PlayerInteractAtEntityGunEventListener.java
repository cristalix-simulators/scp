package dev.matswuuu.scp.lobby.plugin.item.listener.weapon.gun;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.lobby.plugin.Costyl;
import dev.matswuuu.scp.lobby.plugin.item.service.ItemService;
import dev.matswuuu.scp.lobby.plugin.item.service.weapon.gun.GunService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractAtEntityGunEventListener
        implements BukkitEventListener<PlayerInteractAtEntityEvent> {

    ItemService itemService;
    GunService gunService;

    @Override
    public void onEvent(PlayerInteractAtEntityEvent event) {
        var player = event.getPlayer();
        if (itemService.getCurrentItemType(player).equals(ItemNBT.GUN_TYPE)) {
            gunService.shoot(Costyl.players.get(player.getUniqueId()));
        }
    }

}
