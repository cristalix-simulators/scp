package dev.matswuuu.scp.game.role.scp;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.corpse.CorpseData;
import dev.matswuuu.scp.game.corpse.CorpseService;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.role.GameRoleService;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.role.RoleService;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.flexiblenpc.IFlexibleNPC;
import ru.cristalix.wada.util.Color;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP049Manager implements GameLifecycle {

    private static final String SCP_049 = "scp-049";
    private static final String SCP_049_2 = "scp-049-2-%s";
    private static final String SCP_049_REVIVE = "scp049-revive";
    private static final Duration REVIVE_DURATION = Duration.ofSeconds(5);

    Map<UUID, CorpseData> revivingCorpses = new HashMap<>();
    CorpseService corpseService;
    SchedulerService schedulerService;
    GameRoleService roleService;

    @Async
    @Scheduled(fixedRate = 500)
    public void update() {
        var current = System.currentTimeMillis();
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

            if (corpse.getRevivalTime() + REVIVE_DURATION.toMillis() < current) {
                revive(corpse);
                HudUtil.remove(rescuer, SCP_049_REVIVE);
                return true;
            } else {
                return false;
            }
        });
    }

    private void revive(CorpseData corpse) {
        corpseService.removeCorpse(corpse);
        var targetPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(corpse.getOwnerId());
        if (targetPlayer == null) return;

        var revivalCount = targetPlayer.getRevivalCount();
        var role = roleService.getRole(SCP_049_2.formatted(revivalCount));
        targetPlayer.setRole(role);
        roleService.initializePlayerRole(targetPlayer);
        corpseService.reviveCorpse(corpse);
    }

    @Override
    public void initialize(SCPArena arena) {

    }

    @Override
    public void stop(SCPArena arena) {
        for (var playerId : arena.getPlayersIds()) {
            revivingCorpses.remove(playerId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, SCPArena arena) {
        var playerId = player.getPlayer().getUniqueId();
        revivingCorpses.remove(playerId);
    }

    @GenericEventHandler
    public void onPlayerRightClickNpc(PlayerRightClickNpcEvent event) {
        var npc = event.getNpc();
        if (!npc.getBoolean("corpse")) return;

        var player = event.getPlayer();
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        if (!scpPlayer.getRole().getName().equals(SCP_049)) return;

        var targetId = npc.getUUID("playerId");
        var corpse = corpseService.getCorpse(targetId);

        scpPlayer.getStateMap().put(PlayerState.SLOT_FOCUSED,
                System.currentTimeMillis() + REVIVE_DURATION.toMillis());
        HudUtil.useItem(player, SCP_049_REVIVE,
                SCPi18n.SCP_GAME_HUD_SCP_049_REVIVAL, REVIVE_DURATION.toMillis());
        corpse.setRevivalTime(System.currentTimeMillis());
        revivingCorpses.put(scpPlayer.getId(), corpse);
    }

}
