package dev.matswuuu.scp.game.role.scp;

import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.PlayerGameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.util.SCPChannel;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.MobEffect;
import net.minecraft.server.v1_12_R1.MobEffectList;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEffect;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP939Manager implements PlayerGameLifecycle {

    private static final String SCP_939 = "scp-939";
    private static final int GLOW_DISTANCE = 2;

    Set<UUID> players = new HashSet<>();
    SchedulerService schedulerService;
    AbstractSpringPlugin plugin;

    private void glow(Player scp, Player targetPlayer, boolean hidden) {
        if (NBTUtils.hasKey(targetPlayer, SCP_939) &&
                hidden == NBTUtils.getBoolean(targetPlayer, SCP_939)) return;

        NBTUtils.setBoolean(targetPlayer, SCP_939, hidden);
        schedulerService.runTask(() -> {
            if (hidden) {
                scp.hidePlayer(plugin, targetPlayer);
            } else {
                scp.showPlayer(plugin, targetPlayer);
            }

            GameUtil.glow(scp, targetPlayer, Long.MAX_VALUE);
        });
    }

    @Async
    @Scheduled(fixedRate = 500)
    public void glow() {
        for (var playerId : players) {
            var scp = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            var scpPlayer = scp.getPlayer();
            var scpLocation = scpPlayer.getPlayer().getLocation();

            var players = scpLocation.getWorld().getPlayers();
            for (var player : players) {
                var target = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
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
    public void initialize(SCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_939)) {
                players.add(scpPlayer.getId());
            }
        }
    }

    @Override
    public void stop(SCPArena arena) {
        for (var playerId : arena.getPlayersIds()) {
            players.remove(playerId);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, SCPArena arena) {
        players.remove(player.getId());
    }

}
