package dev.matswuuu.scp.player;

import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AnimationService {

    private static final String NBT = "animation";

    Map<Player, Long> animations = new ConcurrentHashMap<>();

    @BukkitScheduled(fixedRate = 100)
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
