package dev.matswuuu.sprukkit.wada.menu.battlepass.commad;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.wada.WadaAddons;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;

@Command(aliases = {"battlepass", "bp"})
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BattlePassMenuCommand {

    WadaAddons wadaAddons;

    @Cooldown(value = 1, id = "battle-pass-menu")
    @CommandHandler
    public void execute(@Sender Player sender) {
        var battlePassMenu = wadaAddons.getMenuManager().getBattlePassMenu();
        battlePassMenu.open(sender);
    }

}
