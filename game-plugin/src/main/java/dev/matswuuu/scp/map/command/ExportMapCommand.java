package dev.matswuuu.scp.map.command;

import dev.matswuuu.scp.map.SCPMapService;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.argument.StringArgument;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;
import ru.cristalix.core.commander.type.CommandExecutorType;

public class ExportMapCommand extends BukkitCommand {

    private final SCPMapService mapService;
    private final StringArgument blocksConfig = new StringArgument("blocksConfig");

    public ExportMapCommand(SCPMapService mapService) {
        super("export");
        this.mapService = mapService;
        setPermission(MapCommand.PERMISSION);
        setAllowedExecutors(CommandExecutorType.PLAYER);
        setArguments(blocksConfig);
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        var player = execution.getSender().getPlayer();
        var blocksConfig = execution.getArgumentValue(this.blocksConfig);
        mapService.exportScheme(blocksConfig).thenAccept(url ->
                player.sendMessage("§c>>> Exported to %s".formatted(url)));
    }

}
