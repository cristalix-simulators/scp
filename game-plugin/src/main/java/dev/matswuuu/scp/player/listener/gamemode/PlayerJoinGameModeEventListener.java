package dev.matswuuu.scp.player.listener.gamemode;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.display.messages.MovementInput;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinGameModeEventListener
        implements BukkitEventListener<PlayerJoinEvent> {

    IDisplayService displayService;

    @Override
    public void onEvent(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var playerProfile = player.getPlayerProfile();
        if (playerProfile.hasProperty("teleportCause") || playerProfile.hasProperty("spectate")) return;

        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setNoDamageTicks(Integer.MAX_VALUE);
        player.setFlySpeed(0);

        var movementInput = MovementInput.builder()
                .allowForward(false)
                .allowBackwards(false)
                .allowLeft(false)
                .allowRight(false)
                .allowJumps(false)
                .allowShift(false)
                .allowSprint(false)
                .build();
        displayService.sendMovementInput(player.getUniqueId(), movementInput);
    }

}
