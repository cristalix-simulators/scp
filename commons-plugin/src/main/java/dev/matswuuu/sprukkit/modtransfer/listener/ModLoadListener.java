package dev.matswuuu.sprukkit.modtransfer.listener;

import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.event.mod.ModLoadedEvent;
import dev.matswuuu.sprukkit.event.player.PlayerModLoadedEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerLoginEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ModLoadListener  {

    ModTransferManager modTransferManager;
    ApplicationEventPublisher eventPublisher;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void oNEvent(PlayerLoginEvent event) {
        var playerId = event.getPlayer().getUniqueId();
        modTransferManager.addPlayerToQueue(playerId);
    }

    @MessageHandler("sprukkit:mod-loaded")
    public void onModLoaded(@Sender Player player, String namespace) {
        modTransferManager.removePlayerFromQueue(player, namespace);
        eventPublisher.publishEvent(new ModLoadedEvent(player));
        new PlayerModLoadedEvent(player, namespace).callEvent();
    }

}
