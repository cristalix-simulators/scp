package dev.matswuuu.scp.item.camouflage;

import dev.matswuuu.scp.role.RoleData;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import gg.cristalix.enginex.Enginex;

import java.util.Collections;

@Component
public class CamouflageManager implements Manager {

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(ChatSend.class, event -> {
        new CamouflageRoleSelectorMenu(Collections.nCopies(50, new RoleData("d-class", ""))).open();
        });
    }

}
