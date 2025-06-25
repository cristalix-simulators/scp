package dev.matswuuu.scp.game.player;

import dev.matswuuu.scp.game.arena.SCPArena;
import dev.matswuuu.scp.game.game.GameLifecycle;
import dev.matswuuu.scp.game.util.GameUtil;
import dev.matswuuu.scp.plugin.configuration.role.Role;
import dev.matswuuu.scp.plugin.player.PlayerState;
import dev.matswuuu.scp.plugin.player.SCPPlayer;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.display.IDisplayService;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StaminaService implements GameLifecycle {

    Set<SCPSessionPlayer> players = new HashSet<>();

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void regainStamina() {
        for (var player : players) {
            regainStamina(player, 16);
        }
    }

    private void updateStamina(SCPSessionPlayer scpPlayer, int stamina) {
        if (scpPlayer.getStateMap().containsKey(PlayerState.UNLIMITED_STAMINA)) {
            scpPlayer.setStamina(SCPPlayer.MAX_STAMINA);
            return;
        }

        var playerStamina = Math.max(0, Math.min(SCPPlayer.MAX_STAMINA, scpPlayer.getStamina() + stamina));
        scpPlayer.setStamina(playerStamina);
    }

    public void regainStamina(SCPSessionPlayer scpPlayer, int stamina) {
        if (scpPlayer.getPlayer().isSprinting()) return;
        if (scpPlayer.getStateMap().containsKey(PlayerState.SCP_106_CORROSION)) {
            return;
        }
        updateStamina(scpPlayer, stamina);
    }

    public void retrieveStamina(SCPSessionPlayer scpPlayer, int stamina) {
        updateStamina(scpPlayer, -stamina);
    }

    @Override
    public void initialize(SCPArena arena) {
        for (var player : arena.<SCPSessionPlayer>getArenaPlayers()) {
            player.setStamina(SCPPlayer.MAX_STAMINA);
            players.add(player);
        }
    }

    @Override
    public void stop(SCPArena arena) {
        for (var player : arena.<SCPSessionPlayer>getArenaPlayers()) {
            players.remove(player);
        }
    }

    @Override
    public void onPlayerQuit(SCPSessionPlayer player, SCPArena arena) {
        players.remove(player);
    }

}
