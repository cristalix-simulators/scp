package dev.matswuuu.scp.queue.hud;

import dev.matswuuu.multiarena.data.queue.QueueData;

import java.util.Collection;
import java.util.UUID;

public interface QueueHudService {

    String WAITING = "$waiting";
    String INIT = "$init";
    String MAX = "$max";
    String LEFT = "$left";

    void sendHud(QueueData queueData);

    void removeHud(Collection<UUID> ids);

}
