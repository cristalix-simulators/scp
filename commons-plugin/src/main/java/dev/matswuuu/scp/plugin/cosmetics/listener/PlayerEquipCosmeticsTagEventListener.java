package dev.matswuuu.scp.plugin.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.TagProperties;
import dev.matswuuu.scp.plugin.cosmetics.tag.TagChatSuffix;
import dev.matswuuu.scp.plugin.cosmetics.tag.TagTabSuffix;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerEquipCosmeticsEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.chat.IChatService;
import ru.cristalix.core.tab.ITabService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerEquipCosmeticsTagEventListener
        implements BukkitEventListener<PlayerEquipCosmeticsEvent> {

    ITabService tabService;
    IChatService chatService;

    @Override
    public void onEvent(PlayerEquipCosmeticsEvent event) {
        if (event.getType() != CosmeticsType.TAG) return;

        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        var properties = event.<TagProperties>getProperties();
        var emoji = properties.getEmoji();

        var tabView = tabService.createConstantTabView();
        tabView.addSuffix(new TagTabSuffix(emoji));
        tabService.setTabView(playerId, tabView);
        tabService.update(player);

        var chatView = chatService.createConstantChatView();
        chatView.addSuffix(new TagChatSuffix(emoji));
        chatService.setChatView(playerId, chatView);
    }

}
