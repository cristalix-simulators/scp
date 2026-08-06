package dev.matswuuu.sprukkit.multiarena.event.player;

import com.destroystokyo.paper.profile.PlayerProfile;
import dev.matswuuu.sprukkit.multiarena.arena.SprukkitArena;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AsyncPlayerPreLoginArenaEvent<T extends SprukkitArena> extends Event {

    public static final HandlerList handlers = new HandlerList();

    UUID playerId;
    PlayerProfile playerProfile;
    T arena;

    @NonFinal
    boolean disconnected;
    @NonFinal
    String disconnectMessage;

    public void setDisconnectMessage(String disconnectMessage) {
        this.disconnectMessage = disconnectMessage;
        this.disconnected = true;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
