package dev.matswuuu.scp.plugin.item.listener.weapon.gun;

import dev.matswuuu.scp.item.ItemNBT;
import dev.matswuuu.scp.plugin.item.service.weapon.gun.GunService;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractGunEventListener
        implements BukkitEventListener<PlayerInteractEvent> {

    SessionPlayerService playerService;
    GunService gunService;

    @Override
    public void onEvent(PlayerInteractEvent event) {
        var player = event.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        if (ItemUtil.getItemType(itemStack).equals(ItemNBT.GUN_TYPE)) {
            var scpPlayer = playerService.getSessionPlayer(player);
            gunService.shoot(scpPlayer, itemStack);
        }
    }

}
