package dev.matswuuu.scp.game.player.listener.gamemode;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.springframework.stereotype.Component;
import ru.cristalix.core.display.IDisplayService;
import ru.cristalix.core.display.messages.MovementInput;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDeathGameModeEventListener
        implements BukkitEventListener<PlayerDeathEvent> {

    IDisplayService displayService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(PlayerDeathEvent event) {
        var player = event.getEntity();
        player.setGameMode(GameMode.SPECTATOR);
        player.setFlySpeed(0.2F);

        var world = player.getWorld();
        for (var stack : event.getDrops()) {
            if (stack != null && stack.getType() != Material.AIR) {
                world.dropItem(player.getLocation(), stack);
            }
        }
        player.getInventory().clear();

        var movementInput = MovementInput.builder()
                .allowForward(true)
                .allowBackwards(true)
                .allowLeft(true)
                .allowRight(true)
                .allowShift(true)
                .allowJumps(true)
                .allowSprint(true)
                .build();
        displayService.sendMovementInput(player.getUniqueId(), movementInput);

        event.setCancelled(true);
    }

}
