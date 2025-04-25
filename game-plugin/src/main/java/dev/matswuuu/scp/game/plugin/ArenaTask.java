package dev.matswuuu.scp.game.plugin;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.craftbukkit.v1_12_R1.scheduler.CraftTask;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ArenaTask extends CraftTask {

    long delay;

    public ArenaTask(Runnable runnable, long period, long delay) {
        super(runnable);
        this.period = period;
        this.delay = delay;
    }

}
