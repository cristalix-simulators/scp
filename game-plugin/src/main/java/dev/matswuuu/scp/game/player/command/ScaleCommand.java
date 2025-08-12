package dev.matswuuu.scp.game.player.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.PlayerCompleterHandler;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.core.datasync.EntityDataParameters;
import ru.cristalix.core.datasync.EntityScaleData;
import ru.cristalix.core.util.UtilEntity;

@Command(
        aliases = "scale",
        permissions = "scp.scale"
)
@Component
public class ScaleCommand {

    @CommandHandler
    public void execute(@Completer(PlayerCompleterHandler.class) Player target,
                        double x,
                        double y,
                        double z) {
        var scale = new EntityScaleData(x, y, z);
        var entityPlayer = PlayerUtil.getEntity(target);
        var dataWatcher = entityPlayer.getDataWatcher();

        if (dataWatcher.c(EntityDataParameters.SCALE_DATA) == null) {
            dataWatcher.register(EntityDataParameters.SCALE_DATA, scale);
        } else {
            dataWatcher.set(EntityDataParameters.SCALE_DATA, scale);
        }
        target.updateProfile();
    }

}
