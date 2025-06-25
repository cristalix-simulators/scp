package dev.matswuuu.scp.game.command.arena;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArenaController;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.CommandTp;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(
        aliases = "arena-tp-all"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArenaTpAllCommand {

    SprukkitArenaController<SprukkitArena> arenaController;

    @CommandHandler
    public void execute(@Sender Player player) {
        var arena = arenaController.getArenaByPlayer(player.getUniqueId());
        if (arena == null) {
            player.sendMessage("No arena found");
            return;
        }

        for (var p : arena.getPlayers()) {
            p.teleport(player);
        }
    }

}
