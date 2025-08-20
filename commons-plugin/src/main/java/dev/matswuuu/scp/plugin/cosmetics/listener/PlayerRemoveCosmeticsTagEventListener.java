package dev.matswuuu.scp.plugin.cosmetics.listener;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.configuration.TagProperties;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerEquipCosmeticsEvent;
import dev.matswuuu.scp.plugin.cosmetics.event.PlayerRemoveCosmeticsEvent;
import dev.matswuuu.scp.plugin.cosmetics.tag.TagChatSuffix;
import dev.matswuuu.scp.plugin.cosmetics.tag.TagTabSuffix;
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
public class PlayerRemoveCosmeticsTagEventListener
        implements BukkitEventListener<PlayerRemoveCosmeticsEvent> {

    ITabService tabService;
    IChatService chatService;

    @Override
    public void onEvent(PlayerRemoveCosmeticsEvent event) {
        if (event.getType() != CosmeticsType.TAG) return;

        var player = event.getPlayer();
        var playerId = player.getUniqueId();
        tabService.setTabView(playerId, tabService.getDefaultTabView());
        tabService.update(player);
        chatService.setChatView(playerId, chatService.getDefaultChatView());
    }

}
