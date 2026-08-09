package dev.matswuuu.scp.cosmetics.handler;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.cosmetics.configuration.TagProperties;
import dev.matswuuu.scp.cosmetics.CosmeticsHandler;
import dev.matswuuu.scp.cosmetics.tag.TagChatSuffix;
import dev.matswuuu.scp.cosmetics.tag.TagTabSuffix;
import dev.matswuuu.scp.player.SCPPlayer;
import org.bukkit.entity.Player;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.tab.ITabService;

import java.util.UUID;

public class TagCosmeticsHandler implements CosmeticsHandler {

    private final ITabService tabService;
    private final IChatService chatService;

    public TagCosmeticsHandler(ITabService tabService, IChatService chatService) {
        this.tabService = tabService;
        this.chatService = chatService;
    }

    @Override
    public void onEquip(SCPPlayer player, CosmeticsType type, CosmeticsProperties properties) {
        TagProperties tagProperties = (TagProperties) properties;
        String emoji = tagProperties.getEmoji();
        UUID playerId = player.getId();

        var tabView = tabService.createConstantTabView();
        tabView.addSuffix(new TagTabSuffix(emoji));
        tabService.setTabView(playerId, tabView);
        tabService.update(player.getPlayer());

        var chatView = chatService.createConstantChatView();
        chatView.addSuffix(new TagChatSuffix(emoji));
        chatService.setChatView(playerId, chatView);
    }

    @Override
    public void onRemove(SCPPlayer player, CosmeticsType type) {
        UUID playerId = player.getId();
        tabService.setTabView(playerId, tabService.getDefaultTabView());
        chatService.setChatView(playerId, chatService.getDefaultChatView());

        Player bukkitPlayer = player.getPlayer();
        if (bukkitPlayer != null) {
            tabService.update(bukkitPlayer);
        }
    }

}
