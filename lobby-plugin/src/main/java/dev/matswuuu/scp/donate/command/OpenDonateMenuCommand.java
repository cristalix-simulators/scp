package dev.matswuuu.scp.donate.command;

import dev.matswuuu.wada.WadaAddons;
import org.bukkit.entity.Player;
import ru.cristalix.core.commander.BukkitCommand;
import ru.cristalix.core.commander.execution.BukkitCommandExecution;

public class OpenDonateMenuCommand extends BukkitCommand {

    public OpenDonateMenuCommand() {
        super("donate");
    }

    @Override
    protected void onHandle(BukkitCommandExecution execution) {
        Player player = execution.getSender().getPlayer();
        WadaAddons.get().getMenuManager().getDonateMenu().open(player);
    }

}
