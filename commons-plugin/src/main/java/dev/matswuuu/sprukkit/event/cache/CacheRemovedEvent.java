package dev.matswuuu.sprukkit.event.cache;

import com.github.benmanes.caffeine.cache.RemovalCause;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CacheRemovedEvent extends Event {

    public static final String DELIMITER = ":";
    public static final HandlerList handlers = new HandlerList();

    String key;
    RemovalCause cause;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public UUID getUniqueId() {
        return UUID.fromString(key.split(DELIMITER)[0]);
    }

    public String getId() {
        return key.split(DELIMITER)[1];
    }

}
