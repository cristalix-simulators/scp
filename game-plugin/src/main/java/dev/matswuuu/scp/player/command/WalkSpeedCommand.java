package dev.matswuuu.scp.player.command;

import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.FloatArgument;
import ru.cristalix.core.commander.argument.PlayerArgument;
import ru.cristalix.core.commander.argument.data.PlayerArgumentInfo;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class WalkSpeedCommand extends BukkitCommand {

    public static final String PERMISSION = "scp.walk-speed";

    private final PlayerArgument target = new PlayerArgument("target");
    private final FloatArgument walkSpeed = new FloatArgument("walkSpeed");

    public WalkSpeedCommand() {
        super("walk-speed");
        setPermission(PERMISSION);
        setArguments(target, walkSpeed);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var targetPlayer = execution.<PlayerArgumentInfo>getArgumentValue(target).getPlayer();
        var walkSpeed = execution.getArgumentValue(this.walkSpeed);
        targetPlayer.setWalkSpeed(walkSpeed);
    }

}
