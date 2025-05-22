package dev.matswuuu.scp.guide;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import ru.cristalix.enginex.Enginex;

@Component
public class DDDDDD implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
            if (event.getMessage().equals("1")) {
                new GuideScreen().open();
                event.setCancelled(true);
            }
        });
    }

}
