package dev.matswuuu.scp.plugin.damage.event;

import dev.matswuuu.scp.plugin.player.SCPPlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerDamageTargetEvent extends PlayerEvent {

    private static final HandlerList handlers = new HandlerList();

    double damage;
    LivingEntity target;

    public PlayerDamageTargetEvent(Player who, double damage, LivingEntity target) {
        super(who);
        this.damage = damage;
        this.target = target;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public <T extends SCPPlayer> T getSCPPlayer() {
        return player.getBungeePlayer();
    }

    public boolean isTargetPlayer() {
        return target instanceof Player;
    }

    public <T extends SCPPlayer> T getTargetPlayer() {
        if (!(target instanceof Player targetPlayer)) {
            throw new IllegalStateException("Target is not a player");
        }
        return targetPlayer.getBungeePlayer();
    }

}
