package dev.matswuuu.scp.game;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import gg.cristalix.enginex.Enginex;

@Component
public class Test implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
            if (!event.getMessage().equals("2")) return;
            new ActiveGamesSelectionMenu().open();
            event.setCancelled(true);
        });
    }

}
