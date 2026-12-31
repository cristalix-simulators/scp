package dev.matswuuu.scp.item.listener.weapon.gun;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.scp.item.service.weapon.gun.GunService;
import dev.matswuuu.scp.player.SessionPlayerService;
import dev.matswuuu.scp.util.SCPChannel;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRechargeGunPayloadListener implements PayloadListener<Void> {

    SessionPlayerService playerService;
    GunService gunService;

    @Override
    public String getChannel() {
        return SCPChannel.GUN_RELOAD;
    }

    @Override
    public void onMessage(Player player, Void message) {
        var scpPlayer = playerService.getSessionPlayer(player);
        gunService.rechargeGun(scpPlayer);
    }

}
