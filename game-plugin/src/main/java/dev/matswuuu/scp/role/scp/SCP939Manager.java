package dev.matswuuu.scp.role.scp;

import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.chat.GameChatService;
import dev.matswuuu.scp.lifecycle.PlayerGameLifecycle;
import dev.matswuuu.scp.player.SCPSessionPlayer;
import dev.matswuuu.scp.util.GameUtil;
import dev.matswuuu.scp.chat.ChatType;
import dev.matswuuu.scp.player.PlayerState;
import dev.matswuuu.scp.role.configuration.Role;
import dev.matswuuu.scp.util.HudUtil;
import dev.matswuuu.scp.util.NBTUtils;
import gg.cristalix.wada.component.multichat.event.PlayerMultiChatEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.Plugin;
import ru.cristalix.core.event.EventContext;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP939Manager implements PlayerGameLifecycle {

    private static final String SCP_939 = "scp-939";
    private static final int GLOW_DISTANCE = 2;

    Set<UUID> players = new HashSet<>();
    Map<UUID, Role> killedRoles = new HashMap<>();
    Plugin plugin;
    GameChatService chatService;

    private void glow(Player scp, Player targetPlayer, boolean hidden) {
        if (NBTUtils.hasKey(targetPlayer, SCP_939) &&
                hidden == NBTUtils.getBoolean(targetPlayer, SCP_939)) return;

        NBTUtils.setBoolean(targetPlayer, SCP_939, hidden);
        var arena = scp.<SCPSessionPlayer>getBungeePlayer().getArena();
        arena.getContext().after(_ -> {
            if (hidden) {
                scp.hidePlayer(plugin, targetPlayer);
            } else {
                scp.showPlayer(plugin, targetPlayer);
            }

            GameUtil.glow(scp, targetPlayer, Long.MAX_VALUE);
        });
    }

    public void glow() {
        for (var playerId : players) {
            var scp = Bukkit.getPlayer(playerId).<SCPSessionPlayer>getBungeePlayer();
            var scpPlayer = scp.getPlayer();
            var scpLocation = scpPlayer.getPlayer().getLocation();

            var players = scpLocation.getWorld().getPlayers();
            for (var player : players) {
                var target = player.<SCPSessionPlayer>getBungeePlayer();
                if (!GameUtil.isHuman(target)) continue;

                if (target.getStateMap().containsKey(PlayerState.SHOT_RECENTLY)) {
                    glow(scpPlayer, target.getPlayer(), false);
                    continue;
                }

                var sneaking = player.isSneaking();
                var distance = player.getLocation().distanceSquared(scpLocation);
                if (sneaking && distance <= GLOW_DISTANCE * GLOW_DISTANCE) {
                    glow(scpPlayer, target.getPlayer(), false);
                    continue;
                } else if (sneaking) {
                    glow(scpPlayer, target.getPlayer(), true);
                    continue;
                }

                glow(scpPlayer, target.getPlayer(), false);
            }
        }
    }

    @Override
    public void preinitialize(GameSCPArena arena) {
        EventContext context = arena.getContext();
        context.every(10, _ -> glow());
        context.subscribe(PlayerMultiChatEvent.class, this::onPlayerMultiChat);
        context.subscribe(PlayerDeathEvent.class, this::onPlayerDeath);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getSCPPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_939)) {
                players.add(scpPlayer.getId());
            }
        }
    }

    @Override
    public void stop(GameSCPArena arena) {
        for (var playerId : arena.getPlayersIds()) {
            players.remove(playerId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        var playerId = player.getId();
        players.remove(playerId);
        killedRoles.remove(playerId);
    }

    private void onPlayerDeath(PlayerDeathEvent event) {
        var player = event.getEntity();
        var killer = player.getKiller();
        if (killer == null) return;

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        var scpKiller = killer.<SCPSessionPlayer>getBungeePlayer();

        var killerId = scpKiller.getId();
        if (players.contains(killerId)) {
            killedRoles.put(killerId, scpPlayer.getRole());
        }
    }

    private void onPlayerMultiChat(PlayerMultiChatEvent event) {
        var player = event.getPlayer();
        if (!players.contains(player.getUniqueId())) return;

        var chatData = event.getChatData();
        var chatType = ChatType.valueOf(chatData.getTag());
        if (chatType != ChatType.HUMAN) return;

        event.setCancelled(true);

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        var killedRole = killedRoles.get(scpPlayer.getId());
        if (killedRole == null) {
            HudUtil.sendMessage(SCPi18n.SCP_GAME_SCP_939_NO_KILL, player);
            return;
        }

        chatService.formatMessage(killedRole, event.getOriginalMessage(), chatType)
                .thenAccept(components -> chatService.sendMessage(player, chatType, components));
    }

}
