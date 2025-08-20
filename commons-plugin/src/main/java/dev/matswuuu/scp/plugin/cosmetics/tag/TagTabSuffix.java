package dev.matswuuu.scp.plugin.cosmetics.tag;

import net.md_5.bungee.api.chat.ComponentBuilder;
import ru.cristalix.core.permissions.IPermissionService;
import ru.cristalix.core.tab.TabTextComponent;
import ru.cristalix.core.text.TextFormat;

import java.util.concurrent.CompletableFuture;

public class TagTabSuffix extends TabTextComponent {

    public TagTabSuffix(String emoji) {
        super(
                0,
                TextFormat.NONE,
                null,
                _ -> CompletableFuture.completedFuture(new ComponentBuilder(emoji).create()),
                (playerId) -> IPermissionService.get().getPermissionContext(playerId).thenApply(context -> {
                    var customProfile = context.getCustomProfile();
                    var tabPriority = context.getDisplayGroup().getPriority();
                    if (customProfile.getTabPriority() != 0) {
                        tabPriority = customProfile.getTabPriority();
                    }

                    return '\ufffe' - tabPriority;
                })
        );
    }

}