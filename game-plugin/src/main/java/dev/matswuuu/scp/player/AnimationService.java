package dev.matswuuu.scp.player;

import dev.matswuuu.scp.arena.GameSCPArena;
import dev.matswuuu.scp.lifecycle.GameLifecycle;
import dev.matswuuu.scp.util.Animation;
import dev.matswuuu.scp.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AnimationService implements GameLifecycle {

    private static final String NBT = "animation";

    Map<Player, Long> animations = new ConcurrentHashMap<>();

    @Override
    public void preinitialize(GameSCPArena arena) {
        var context = arena.getContext();
        context.subscribe(PlayerAnimationEvent.class, this::onAnimation);
        context.every(20, _ -> update());
    }

    private void onAnimation(PlayerAnimationEvent event) {
        if (event.getAnimationType() != PlayerAnimationType.ARM_SWING) return;

        var player = event.getPlayer();
        var scpPlayer = player.<SCPSessionPlayer>getBungeePlayer();
        play(scpPlayer, Animation.ATTACK);
    }

    public void update() {
        long current = System.currentTimeMillis();
        animations.entrySet().removeIf(e -> {
            if (current > e.getValue()) {
                var player = e.getKey();
                NBTUtils.removeKey(player, NBT);
                player.updateProfile();
                return true;
            }

            return false;
        });
    }

    public void play(Player player, String animationId, long millis) {
        if (animations.containsKey(player)) return;

        NBTUtils.setString(player, NBT, animationId);
        player.updateProfile();
        animations.put(player, System.currentTimeMillis() + millis);
    }

    public void play(SCPSessionPlayer scpPlayer, String actionId) {
        var role = scpPlayer.getRole();
        if (role == null) return;

        var model = role.getModel();
        var millis = model.animations().get(actionId);
        if (millis != null) {
            play(scpPlayer.getPlayer(), actionId, millis);
        }
    }

}
