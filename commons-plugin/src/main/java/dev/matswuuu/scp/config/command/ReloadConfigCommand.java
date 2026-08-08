package dev.matswuuu.scp.config.command;

import dev.matswuuu.config.ConfigurationService;
import lombok.extern.slf4j.Slf4j;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

@Slf4j
public class ReloadConfigCommand extends BukkitCommand {

    private final ConfigurationService configService;

    public ReloadConfigCommand(ConfigurationService configService) {
        super("config");
        this.configService = configService;
        setPermission("scp.config.reload");
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        long start = System.currentTimeMillis();
        try {
            configService.reload();
            long end = System.currentTimeMillis();
            execution.getSender().sendMessage("Reloaded config in %sms".formatted(end - start));
        } catch (Exception e) {
            log.error("Failed to reload config", e);
            execution.getSender().sendMessage("Unexpected error occurred during config reloading: " + e.getMessage());
        }
    }

}
