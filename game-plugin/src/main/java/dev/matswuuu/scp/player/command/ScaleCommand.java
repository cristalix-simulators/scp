package dev.matswuuu.scp.player.command;

import dev.matswuuu.scp.util.PlayerUtil;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.DoubleArgument;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.datasync.EntityDataParameters;
import ru.cristalix.core.datasync.EntityScaleData;

public class ScaleCommand extends BukkitCommand {

    public static final String PERMISSION = "scp.scale";

    private final PlayerArgument target = new PlayerArgument("target");
    private final DoubleArgument x = new DoubleArgument("x");
    private final DoubleArgument y = new DoubleArgument("y");
    private final DoubleArgument z = new DoubleArgument("z");

    public ScaleCommand() {
        super("scale");
        setPermission(PERMISSION);
        setArguments(target, x, y, z);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var targetPlayer = execution.<PlayerArgumentInfo>getArgumentValue(target).getPlayer();
        var scale = new EntityScaleData(
                execution.getArgumentValue(x),
                execution.getArgumentValue(y),
                execution.getArgumentValue(z));
        var entityPlayer = PlayerUtil.getEntity(targetPlayer);
        var dataWatcher = entityPlayer.getDataWatcher();

        if (dataWatcher.c(EntityDataParameters.SCALE_DATA) == null) {
            dataWatcher.register(EntityDataParameters.SCALE_DATA, scale);
        } else {
            dataWatcher.set(EntityDataParameters.SCALE_DATA, scale);
        }
        targetPlayer.updateProfile();
    }

}
