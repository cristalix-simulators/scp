package dev.matswuuu.scp.plugin.cosmetics.tag;

import net.md_5.bungee.api.chat.ComponentBuilder;
import ru.cristalix.core.chat.ChatTextComponent;
import ru.cristalix.core.text.TextFormat;

import java.util.concurrent.CompletableFuture;

public class TagChatSuffix extends ChatTextComponent {

    public TagChatSuffix(String emoji) {
        super(
                0,
                TextFormat.NONE,
                null,
                _ -> CompletableFuture.completedFuture(new ComponentBuilder(emoji).create())
        );
    }

}