package dev.matswuuu.scp.role.scp.scp939;

import dev.matswuuu.config.ConfigSupplier;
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
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP939Manager implements PlayerGameLifecycle {

    private static final String SCP_939 = "scp-939";

    Map<UUID, Role> killedRoles = new HashMap<>();
    Plugin plugin;
    GameChatService chatService;
    ConfigSupplier<SCP939Properties> scp939Config;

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

    public void glow(Set<UUID> uuids) {
        var glowDistance = scp939Config.get().getGlowDistance();
        for (var playerId : uuids) {
            var bukkitPlayer = Bukkit.getPlayer(playerId);
            if (bukkitPlayer == null) continue;
            var scp = bukkitPlayer.<SCPSessionPlayer>getBungeePlayer();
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
                if (sneaking && distance <= glowDistance * glowDistance) {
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
        context.subscribe(PlayerMultiChatEvent.class, this::onPlayerMultiChat);
        context.subscribe(PlayerDeathEvent.class, this::onPlayerDeath);
    }

    @Override
    public void initialize(GameSCPArena arena) {
        var uuids = arena.getSCPPlayers().stream()
                .filter(scpPlayer -> scpPlayer.getRole().getName().equals(SCP_939))
                .map(SCPSessionPlayer::getId)
                .collect(Collectors.toSet());
        arena.getContext().every(scp939Config.get().getUpdateIntervalTicks(), _ -> glow(uuids));
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, GameSCPArena arena) {
        killedRoles.remove(player.getId());
    }

    private void onPlayerDeath(PlayerDeathEvent event) {
        var player = event.getEntity();
        var killer = player.getKiller();
        if (killer == null) return;

        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        var scpKiller = killer.<SCPSessionPlayer>getBungeePlayer();

        var killerId = scpKiller.getId();
        if (scpKiller.getRole().getName().equals(SCP_939)) {
            killedRoles.put(killerId, scpPlayer.getRole());
        }
    }

    private void onPlayerMultiChat(PlayerMultiChatEvent event) {
        var player = event.getPlayer();
        if (!player.<SCPSessionPlayer>getBungeePlayer().getRole().getName().equals(SCP_939)) return;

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
