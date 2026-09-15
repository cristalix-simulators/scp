package dev.matswuuu.scp.role.scp.scp049;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.corpse.CorpseData;
import dev.matswuuu.scp.corpse.CorpseService;
import dev.matswuuu.scp.item.service.scp.SCP207Manager;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.role.GameRoleService;
import dev.matswuuu.scp.role.reborn.RebornService;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.util.HudUtil;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import ru.cristalix.core.event.EventContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP049Manager implements PlayerGameLifecycle {

    private static final String SCP_049 = "scp-049";
    private static final String SCP_049_2 = "scp-049-2-%s";
    private static final String SCP_049_REVIVE = "scp049-revive";

    Map<UUID, CorpseData> revivingCorpses = new HashMap<>();
    CorpseService corpseService;
    GameRoleService roleService;
    RebornService rebornService;
    SCP207Manager scp207Manager;
    ConfigSupplier<SCP049Properties> scp049Config;

    public void update() {
        var current = System.currentTimeMillis();
        var reviveDuration = scp049Config.get().getReviveDuration().toMillis();
        revivingCorpses.entrySet().removeIf(e -> {
            var corpse = e.getValue();

            var rescuer = Bukkit.getPlayer(e.getKey());
            if (rescuer == null) {
                corpse.setRevivalTime(0);
                return true;
            }

            var npc = corpse.getNpc();
            if (npc.getBoolean("removed") || !corpse.isNear(rescuer)) {
                corpse.setRevivalTime(0);
                HudUtil.remove(rescuer, SCP_049_REVIVE);
                return true;
            }

            if (corpse.getRevivalTime() + reviveDuration < current) {
                revive(corpse, rescuer.getLocation());
                HudUtil.remove(rescuer, SCP_049_REVIVE);
                return true;
            } else {
                return false;
            }
        });
    }

    /**
     * Проверяет, может ли владелец трупа быть превращён в SCP-049-2.
     * SCP (например SCP-035) иммунны к обращению — превращаются только
     * не-SCP роли и уже существующие SCP-049-2 (цепочка scp-049-2-0/1/2).
     */
    private boolean isRevivalAllowed(SCPSessionPlayer targetPlayer) {
        if (targetPlayer == null
                || targetPlayer.isAlive()
                || rebornService.isWaitingRespawn(targetPlayer.getId())) return false;

        var role = targetPlayer.getRole();
        if (role == null) return false;

        return !GameClass.SCP.equals(role.getGroup())
                || GameClass.SCP_049.equals(role.getSubgroup());
    }

    private void revive(CorpseData corpse, Location rescuerLocation) {
        corpseService.removeCorpse(corpse);

        var player = Bukkit.getPlayer(corpse.getOwnerId());
        if (player == null) return;
        SCPSessionPlayer targetPlayer = player.getBungeePlayer();

        // Владелец трупа уже возрождается волной, жив или не может стать 049-2 —
        // превращение в 049-2 невозможно
        if (!isRevivalAllowed(targetPlayer)) return;

        targetPlayer.getStateMap().clear();
        scp207Manager.removeEffect(targetPlayer);

        var revivalCount = targetPlayer.getRevivalCount();
        var role = roleService.getRole(SCP_049_2.formatted(revivalCount));
        targetPlayer.setRole(role);
        roleService.initializePlayerRole(targetPlayer);

        player.setAllowFlight(false);
        player.setFlying(false);
        player.setFlySpeed(1);

        corpseService.reviveCorpse(corpse, rescuerLocation);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(scp049Config.get().getUpdateIntervalTicks(), _ -> update());
        context.subscribe(PlayerFlexibleNpcInteractEvent.class, this::onPlayerRightClickNpc);
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var playerId : arena.getPlayersIds()) {
            revivingCorpses.remove(playerId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        var playerId = player.getPlayer().getUniqueId();
        revivingCorpses.remove(playerId);
    }

    private void onPlayerRightClickNpc(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (!npc.getBoolean("corpse")) return;

        var player = event.getPlayer();
        if (player == null) return;
        SCPSessionPlayer scpPlayer = player.getBungeePlayer();

        if (!scpPlayer.getRole().getName().equals(SCP_049)) return;

        var targetId = npc.getUUID("playerId");
        var corpse = corpseService.getCorpse(targetId);
        if (corpse == null) return;

        // Не даём начинать оживление, если владелец трупа оффлайн, возрождается
        // волной, уже жив или не может стать 049-2 (SCP, кроме 049-2, иммунны)
        var owner = Bukkit.getPlayer(targetId);
        if (owner == null) return;
        SCPSessionPlayer ownerPlayer = owner.getBungeePlayer();
        if (!isRevivalAllowed(ownerPlayer)) return;

        var reviveDuration = scp049Config.get().getReviveDuration().toMillis();
        scpPlayer.getStateMap().put(PlayerState.SLOT_FOCUSED,
                System.currentTimeMillis() + reviveDuration);
        HudUtil.useItem(player, SCP_049_REVIVE,
                SCPi18n.SCP_GAME_HUD_SCP_049_REVIVAL, reviveDuration);
        corpse.setRevivalTime(System.currentTimeMillis());
        revivingCorpses.put(scpPlayer.getId(), corpse);
    }

}
