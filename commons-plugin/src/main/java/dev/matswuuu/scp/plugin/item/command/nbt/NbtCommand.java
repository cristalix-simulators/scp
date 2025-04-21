package dev.matswuuu.scp.plugin.item.command.nbt;

import dev.matswuuu.sprukkit.command.annotations.Command;
import org.springframework.stereotype.Component;

@Command(
        aliases = "nbt",
        permissions = NbtCommand.PERMISSION,
        executable = false
)
@Component
public class NbtCommand {

    public static final String PERMISSION = "scp.admin.nbt";

}
