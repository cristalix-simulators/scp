package dev.matswuuu.sprukkit.core.spectate;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.plugin.Plugin;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Service;
import ru.cristalix.core.commander.IBukkitCommanderService;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.spectate.SpectateService;

@DependsOn("commandService")
@Service
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SprukkitSpectateService extends SpectateService {

    @Value("${sprukkit.core.spectate.command:false}")
    boolean registerCommand;

    public SprukkitSpectateService(Plugin plugin, IPermissionService permissionService, IBukkitCommanderService commanderService) {
        super(plugin, permissionService, commanderService);
    }

    @Override
    public void enable() throws Exception {
        super.enable();
        if (registerCommand) registerPlayerCommand();
    }

}
