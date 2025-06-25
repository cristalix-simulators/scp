package dev.matswuuu.scp.game.item.consumable.healing;

import dev.matswuuu.scp.GameClass;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.game.corpse.CorpseData;
import dev.matswuuu.scp.game.corpse.CorpseService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.util.HudUtil;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import dev.matswuuu.sprukkit.wada.npc.SprukkitNPC;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.module.flexiblenpc.IFlexibleNPC;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FirstAidManager {

    private static final String FIRST_AID = "first-aid";
    private static final Duration REVIVE_DURATION = Duration.ofSeconds(4);
    private static final int REVIVE_HEALTH = 10;

    Map<UUID, CorpseData> revivingCorpses = new HashMap<>();
    CorpseService corpseService;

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
                HudUtil.remove(rescuer, FIRST_AID);
                return true;
            }

            if (corpse.getRevivalTime() + REVIVE_DURATION.toMillis() < current) {
                var rescuerPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(rescuer);
                revive(rescuerPlayer, corpse);
                HudUtil.remove(rescuer, FIRST_AID);
                return true;
            } else {
                return false;
            }
        });
    }

    private void revive(SCPSessionPlayer rescuerPlayer, CorpseData corpse) {
        corpseService.removeCorpse(corpse);
        var targetPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(corpse.getOwnerId());
        if (targetPlayer == null) return;

        targetPlayer.setHealth(REVIVE_HEALTH);
        corpseService.reviveCorpse(corpse);

        var rescuer = rescuerPlayer.getPlayer();
        var itemStack = rescuer.getInventory().getItemInMainHand();
        itemStack.setAmount(itemStack.getAmount() - 1);
    }

    public void revive(SCPSessionPlayer scpPlayer, SprukkitNPC npc) {
        var targetId = npc.getUUID("playerId");
        var corpse = corpseService.getCorpse(targetId);
        var targetPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(targetId);
        if (targetPlayer.getRevivalCount() > 1) return;

        var player = scpPlayer.getPlayer();
        if (!corpse.isNear(player)) return;

        if (!scpPlayer.getRole().getGroup().equals(targetPlayer.getRole().getGroup())) return;

        var killer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(corpse.getKiller());
        if (killer != null && killer.getRole().getGroup().equals(GameClass.SCP)) return;

        scpPlayer.getStateMap().put(PlayerState.SLOT_FOCUSED,
                System.currentTimeMillis() + REVIVE_DURATION.toMillis());
        HudUtil.useItem(player, FIRST_AID,
                SCPi18n.SCP_GAME_HUD_FIRST_AID_REVIVAL, REVIVE_DURATION.toMillis());
        corpse.setRevivalTime(System.currentTimeMillis());
        revivingCorpses.put(scpPlayer.getId(), corpse);
    }

}
