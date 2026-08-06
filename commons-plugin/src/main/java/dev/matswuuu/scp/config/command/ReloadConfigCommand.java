package dev.matswuuu.scp.config.command;

import dev.matswuuu.config.ConfigurationService;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class ReloadConfigCommand extends BukkitCommand {

    private final ConfigurationService configService;

    public ReloadConfigCommand(ConfigurationService configService) {
        super("config");
        this.configService = configService;
        setPermission("simulator.config.reload");
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        long start = System.currentTimeMillis();
        try {
            configService.reload();
            long end = System.currentTimeMillis();
            execution.getSender().sendMessage("Reloaded config in %sms".formatted(end - start));
        } catch (Exception e) {
            execution.getSender().sendMessage("Unexpected error occurred during config reloading");
        }
    }

}
