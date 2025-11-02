package dev.matswuuu.scp.plugin.item.command;

import dev.matswuuu.scp.item.ItemGroup;
import dev.matswuuu.scp.plugin.item.menu.ItemSelectMenu;
import dev.matswuuu.scp.plugin.item.service.ItemService;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.structureoutline.data.StructureOutline;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.EnumSet;

@SubCommand(
        parent = ItemCommand.class,
        value = @Command(
                aliases = "menu"
//                permissions = "scp.item"
        )
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemMenuCommand {

    ItemSelectMenu itemSelectMenu;

    @CommandHandler
    public void execute(@Sender Player sender) {
        itemSelectMenu.open(sender, EnumSet.allOf(ItemGroup.class));
    }

}
