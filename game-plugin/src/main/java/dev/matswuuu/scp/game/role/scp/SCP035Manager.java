package dev.matswuuu.scp.game.role.scp;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.damage.DamageService;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityLiving;
import net.minecraft.server.v1_12_R1.MobEffect;
import net.minecraft.server.v1_12_R1.MobEffectList;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEffect;
import org.bukkit.GameMode;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SCP035Manager implements GameLifecycle {

    private static final String SCP_035 = "scp-035";
    private static final int DAMAGE = 1;

    Map<UUID, SCPArena> players = new HashMap<>();
    DamageService damageService;
    Wada wada;

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void blink() {
        for (var playerId : players.keySet()) {
            var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(playerId);
            var player = scpPlayer.getPlayer();
            if (player.getGameMode() == GameMode.SPECTATOR) continue;

            wada.getHudManager().sendVignette(scpPlayer.getPlayer(), Color.RED, 1.2, 0.86);
            damageService.damage(player, player, DAMAGE, false);
        }
    }

    @Override
    public void initialize(SCPArena arena) {
        for (var scpPlayer : arena.<SCPSessionPlayer>getArenaPlayers()) {
            var playerRole = scpPlayer.getRole().getName();
            if (playerRole.equals(SCP_035)) {
                players.put(scpPlayer.getId(), arena);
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
