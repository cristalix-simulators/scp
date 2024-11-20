package dev.matswuuu.scp.lobby.plugin;

import dev.matswuuu.sprukkit.bootstarter.event.PluginInitializedEvent;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.TabCompleter;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Command(aliases = "world")
@Component
public class Cmd {

    @EventListener(PluginInitializedEvent.class)
    public void initialize() {
        net.minecraft.server.v1_12_R1.World.DISABLE_BLOCK_PHYSICS = true;
    }

    @CommandHandler
    public void a(@Sender Player player,
                  @Completer(Cmpltr.class) UUID world,
                  @DefaultValue int x,
                  @DefaultValue int y,
                  @DefaultValue int z) {
        var w = Bukkit.getWorld(world);

        if (y == 0) y = 100;

        player.teleport(new Location(w, x, y, z));
    }

    @TabCompleter
    @Component
    public static class Cmpltr {

        @CompleterHandler
        public List<String> v(@Sender Player player) {
            return Bukkit.getWorlds().stream()
                    .filter(w -> w.getEnvironment() == World.Environment.NORMAL)
                    .map(w -> String.valueOf(w.getUID()))
                    .toList();
        }

    }

}
