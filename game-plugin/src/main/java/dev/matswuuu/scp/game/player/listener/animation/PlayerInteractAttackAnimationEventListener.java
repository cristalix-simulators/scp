package dev.matswuuu.scp.game.player.listener.animation;

import dev.matswuuu.scp.game.player.AnimationService;
import dev.matswuuu.scp.game.player.SCPSessionPlayer;
import dev.matswuuu.scp.game.util.Animation;
import dev.matswuuu.scp.plugin.role.configuration.Model;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.util.player.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractAttackAnimationEventListener
        implements BukkitEventListener<PlayerAnimationEvent> {

    AnimationService animationService;

    @Override
    public boolean isIgnoringCancelled() {
        return true;
    }

    @Override
    public void onEvent(PlayerAnimationEvent event) {
        var animationType = event.getAnimationType();
        if (animationType != PlayerAnimationType.ARM_SWING) return;

        var player = event.getPlayer();
        var scpPlayer = GamePlayerUtil.<SCPSessionPlayer>getGamePlayer(player);
        animationService.play(scpPlayer, Animation.ATTACK);
    }

}
