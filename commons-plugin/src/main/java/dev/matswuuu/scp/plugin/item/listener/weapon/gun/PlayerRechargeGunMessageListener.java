package dev.matswuuu.scp.plugin.item.listener.weapon.gun;

import dev.matswuuu.scp.plugin.item.service.weapon.gun.GunService;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerRechargeGunMessageListener {

    SessionPlayerService playerService;
    GunService gunService;

    @MessageHandler(SCPChannel.NAMESPACE + "gun-recharge")
    public void onMessage(@Sender Player player) {
        var scpPlayer = playerService.getSessionPlayer(player);
        gunService.rechargeGun(scpPlayer);
    }

}
