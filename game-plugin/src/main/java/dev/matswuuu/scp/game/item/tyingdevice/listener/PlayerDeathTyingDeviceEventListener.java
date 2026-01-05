package dev.matswuuu.scp.game.item.tyingdevice.listener;

import dev.matswuuu.scp.game.arena.GameSCPArena;
import dev.matswuuu.scp.game.item.tyingdevice.TyingDeviceService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.item.SCPNBT;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.util.ItemUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.multiarena.event.ArenaEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDeathTyingDeviceEventListener
        implements ArenaEventListener<PlayerDeathEvent, GameSCPArena> {

    TyingDeviceService tyingDeviceService;

    @Override
    public void onEvent(PlayerDeathEvent event, GameSCPArena arena) {
        var gamePlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(event.getEntity());
        tyingDeviceService.untieAll(arena, gamePlayer);
    }

}
