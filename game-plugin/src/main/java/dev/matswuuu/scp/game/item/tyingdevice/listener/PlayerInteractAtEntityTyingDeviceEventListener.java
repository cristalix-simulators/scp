package dev.matswuuu.scp.game.item.tyingdevice.listener;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.game.item.tyingdevice.TyingDeviceService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractAtEntityTyingDeviceEventListener
        implements BukkitEventListener<PlayerInteractAtEntityEvent> {

    TyingDeviceService tyingDeviceService;

    @Override
    public void onEvent(PlayerInteractAtEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        var player = event.getPlayer();
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer((player));
        if (scpPlayer.getRole().getGroup().equals(GameClass.SCP)) return;

        var stateMap = scpPlayer.getStateMap();
        if (stateMap.containsKey(PlayerState.SLOT_FOCUSED)) return;

        var itemStack = player.getInventory().getItemInMainHand();
        if (ItemUtil.getItemType(itemStack).equals(SCPNBT.TYING_DEVICE_TYPE)) {
            var rightClicked = event.getRightClicked();
            if (!(rightClicked instanceof Player target)) return;

            var targetPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(target);
            if (!tyingDeviceService.isTieable(scpPlayer, targetPlayer)) return;

            tyingDeviceService.startTying(scpPlayer, targetPlayer);
        }
    }

}
