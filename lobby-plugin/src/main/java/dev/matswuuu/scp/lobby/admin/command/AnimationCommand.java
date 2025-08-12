package dev.matswuuu.scp.lobby.admin.command;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(
        aliases = "animation",
        permissions = "scp.animation"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AnimationCommand {

    SchedulerService schedulerService;

    @CommandHandler
    public void execute(@Sender Player player, String animation, double duration) {
        NBTUtils.setString(player, "animation", animation);
        player.updateProfile();

        if (duration < 100) {
            schedulerService.runTaskLater(() -> {
                NBTUtils.removeKey(player, "animation");
                player.updateProfile();
            }, (long) (duration * 20));
        }
    }

}
