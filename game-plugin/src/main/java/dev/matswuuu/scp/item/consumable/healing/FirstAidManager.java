package dev.matswuuu.scp.item.consumable.healing;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.corpse.CorpseData;
import dev.matswuuu.scp.corpse.CorpseService;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.util.ItemUtil;
import gg.cristalix.wada.component.flexiblenpc.common.FlexibleNPC;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import ru.cristalix.core.event.EventContext;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FirstAidManager implements GameLifecycle {

    private static final String FIRST_AID = "first-aid";
    private static final Duration REVIVE_DURATION = Duration.ofSeconds(4);
    private static final int REVIVE_HEALTH = 10;

    Map<UUID, CorpseData> revivingCorpses = new HashMap<>();
    CorpseService corpseService;

    public void update() {
        var current = System.currentTimeMillis();
        revivingCorpses.entrySet().removeIf(e -> {
            var corpse = e.getValue();

            var rescuer = Bukkit.getPlayer(e.getKey());
            if (rescuer == null) {
                corpse.setRevivalTime(0);
                return true;
            }

            if (Bukkit.getPlayer(corpse.getOwnerId()) == null) {
                corpse.setRevivalTime(0);
                HudUtil.remove(rescuer, FIRST_AID);
                corpseService.removeCorpse(corpse);
                return true;
            }

            var npc = corpse.getNpc();
            if (npc.getBoolean("removed") || !corpse.isNear(rescuer)) {
                corpse.setRevivalTime(0);
                HudUtil.remove(rescuer, FIRST_AID);
                return true;
            }

            if (corpse.getRevivalTime() + REVIVE_DURATION.toMillis() < current) {
                var rescuerPlayer = rescuer.<SCPSessionPlayer>getBungeePlayer();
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
        var bukkitTarget = Bukkit.getPlayer(corpse.getOwnerId());
        if (bukkitTarget == null) return;
        var targetPlayer = bukkitTarget.<SCPSessionPlayer>getBungeePlayer();

        targetPlayer.setHealth(REVIVE_HEALTH);
        corpseService.reviveCorpse(corpse);

        var rescuer = rescuerPlayer.getPlayer();
        var itemStack = rescuer.getInventory().getItemInMainHand();
        if (itemStack.getAmount() <= 1) {
            rescuer.getInventory().setItemInMainHand(null);
        } else {
            itemStack.setAmount(itemStack.getAmount() - 1);
        }
    }

    public void revive(SCPSessionPlayer scpPlayer, FlexibleNPC npc) {
        var targetId = npc.getUUID("playerId");
        var corpse = corpseService.getCorpse(targetId);
        if (corpse == null || npc.getBoolean("removed")) return;

        var bukkitTarget = Bukkit.getPlayer(targetId);
        if (bukkitTarget == null) return;
        var targetPlayer = bukkitTarget.<SCPSessionPlayer>getBungeePlayer();
        if (targetPlayer.getRevivalCount() > 0) return;

        var player = scpPlayer.getPlayer();
        if (!corpse.isNear(player)) return;

        if (!scpPlayer.getRole().getGroup().equals(targetPlayer.getRole().getGroup())) return;

        if (corpse.isKilledBySCP()) return;

        scpPlayer.getStateMap().put(PlayerState.SLOT_FOCUSED,
                System.currentTimeMillis() + REVIVE_DURATION.toMillis());
        HudUtil.useItem(player, FIRST_AID,
                SCPi18n.SCP_GAME_HUD_FIRST_AID_REVIVAL, REVIVE_DURATION.toMillis());
        corpse.setRevivalTime(System.currentTimeMillis());
        revivingCorpses.put(scpPlayer.getId(), corpse);
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(10, _ -> update());
        context.subscribe(PlayerFlexibleNpcInteractEvent.class, this::onPlayerRightClickNpc);
    }

    private void onPlayerRightClickNpc(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (!npc.getBoolean("corpse")) return;

        var player = event.getPlayer();
        var itemStack = player.getInventory().getItemInMainHand();
        if (!ItemUtil.getItemName(itemStack).equals(FIRST_AID)) return;

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        revive(scpPlayer, npc);
    }

}
