package dev.matswuuu.scp.queue.listener;

import dev.matswuuu.scp.player.data.SCPGamePlayer;
import dev.matswuuu.scp.role.LobbyRoleService;
import dev.matswuuu.scp.util.MetadataKey;
import dev.matswuuu.scp.util.NBTUtils;
import dev.matswuuu.scp.queue.QueueService;
import dev.matswuuu.scp.queue.event.PlayerJoinQueueEvent;
import gg.cristalix.wada.component.flexiblenpc.event.PlayerFlexibleNpcInteractEvent;
import gg.cristalix.wada.component.queue.event.PlayerLeaveQueueEvent;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.cristalix.core.GlobalSerializers;
import ru.cristalix.core.util.ProfileUtil;

import java.util.List;
import java.util.SequencedSet;
import java.util.Set;

@Slf4j
public class QueueEventListener implements Listener {

    private static final String ARENA_NAME_KEY = "arenaName";
    private static final String ARENA_TYPE_KEY = "arenaType";
    private static final String KEY = "game-selection";

    private final QueueService queueService;
    private final LobbyRoleService roleService;

    public QueueEventListener(QueueService queueService, LobbyRoleService roleService) {
        this.queueService = queueService;
        this.roleService = roleService;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        var playerId = event.getPlayer().getUniqueId();
        queueService.leaveQueue(playerId, false);
    }

    @EventHandler
    public void onPlayerLeaveQueue(PlayerLeaveQueueEvent event) {
        var playerId = event.getPlayer().getUniqueId();
        queueService.leaveQueue(playerId, true);
    }

    @EventHandler
    public void onNpcInteract(PlayerFlexibleNpcInteractEvent event) {
        var npc = event.getNpc();
        if (!npc.hasMetadata(ARENA_NAME_KEY) || !npc.hasMetadata(ARENA_TYPE_KEY)) return;

        var playerId = event.getPlayer().getUniqueId();
        var name = npc.getString(ARENA_NAME_KEY);
        var type = npc.getString(ARENA_TYPE_KEY);
        queueService.joinQueue(playerId, name, type, true);
    }

    @EventHandler
    public void onInteractQueueItem(PlayerInteractEvent event) {
        var action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        var value = NBTUtils.getString(event.getItem(), "scp", "");
        if (value.equals(KEY)) {
            var player = event.getPlayer();
            queueService.joinQueue(player.getUniqueId(), "SCP_NEW", "GAME", true);
        }
    }

    @EventHandler
    public void onJoinQueue(PlayerJoinQueueEvent event) {
        var player = event.getPlayer();
        SCPGamePlayer gamePlayer = player.getBungeePlayer();
        var metadata = event.getTransferMetadata();

        var chosenRole = gamePlayer.getChosenRole();
        if (chosenRole == null) {
            SequencedSet<String> roles = roleService.getSortedRoles(gamePlayer).sequencedKeySet();
            metadata.put(MetadataKey.ROLES, GlobalSerializers.toJson(roles));
        } else {
            metadata.put(MetadataKey.CHOSEN_ROLE, chosenRole);
        }

        var chosenMap = gamePlayer.getChosenMap();
        if (chosenMap != null) {
            metadata.put(MetadataKey.CHOSEN_MAP, chosenMap);
        }
    }

    @EventHandler
    public void onJoinTargetQueue(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var profile = player.getPlayerProfile();
        var targetName = ProfileUtil.getProperties(profile, MetadataKey.TARGET_QUEUE_NAME);
        var targetType = ProfileUtil.getProperties(profile, MetadataKey.TARGET_QUEUE_TYPE);
        if (targetName != null && targetType != null) {
            log.info("{} Joining target queue {}:{}", player.getName(), targetName, targetType);
            queueService.joinQueue(player.getUniqueId(), targetName, targetType, true);
        }
    }

}
