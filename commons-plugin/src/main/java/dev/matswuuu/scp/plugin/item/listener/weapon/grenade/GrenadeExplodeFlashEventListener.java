package dev.matswuuu.scp.plugin.item.listener.weapon.grenade;

import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.item.event.item.weapon.GrenadeExplodeEvent;
import dev.matswuuu.scp.plugin.player.SessionPlayerService;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.NBTUtils;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.screendimmer.data.ScreenDimmer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import gg.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GrenadeExplodeFlashEventListener
        implements BukkitEventListener<GrenadeExplodeEvent> {

    SessionPlayerService playerService;
    Wada wada;

    @Override
    public void onEvent(GrenadeExplodeEvent event) {
        var grenade = event.getThrownGrenade();
        var itemStack = grenade.getItemStack();
        if (!NBTUtils.hasKey(itemStack, SCPNBT.FLASH_GRENADE_FLASH_DURATION)) return;

        var duration = NBTUtils.getLong(itemStack, SCPNBT.FLASH_GRENADE_FLASH_DURATION);
        var removeTime = System.currentTimeMillis() + duration * 1_000;
        var screenDimmerManager = wada.getScreenDimmerManager();

        for (var entity : event.getVictims()) {
            if (!(entity instanceof Player player)) continue;

            var gamePlayer = playerService.getSessionPlayer(player);
            if (gamePlayer.getStateMap().containsKey(PlayerState.FLASHED_INVULNERABLE)) continue;

            gamePlayer.getStateMap().put(PlayerState.FLASHED, removeTime);
            var screenDimmer = ScreenDimmer.builder()
                            .color(Palette.WHITE)
                            .fadeInTime(0)
                            .fadeOutTime(0)
                            .displayTime(duration)
                            .build();
            screenDimmerManager.show(screenDimmer, player);
            ModTransferManager.get().send(SCPChannel.FLASH_GRENADE_EXPLODE, player, duration);
        }
    }

}
