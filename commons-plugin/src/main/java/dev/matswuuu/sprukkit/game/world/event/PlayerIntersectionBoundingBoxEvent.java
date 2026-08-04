package dev.matswuuu.sprukkit.game.world.event;

import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@ToString
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerIntersectionBoundingBoxEvent extends PlayerEvent {

    private static final HandlerList handlers = new HandlerList();

    String id;
    BoundingBox boundingBox;
    State state;

    public PlayerIntersectionBoundingBoxEvent(Player who,
                                              String id,
                                              BoundingBox boundingBox,
                                              State state) {
        super(who);
        this.id = id;
        this.boundingBox = boundingBox;
        this.state = state;
    }

    public <T extends GamePlayer> T getGamePlayer() {
        return GamePlayerUtil.getGamePlayer(player);
    }

    @SuppressWarnings("unchecked")
    public <T extends BoundingBox> T getBoundingBox() {
        return (T) boundingBox;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public enum State {
        JOIN,
        LEAVE
    }

}
