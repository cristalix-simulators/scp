package dev.matswuuu.scp.game.plugin;

import dev.matswuuu.sprukkit.multiarena.annotation.arena.schedule.ArenaSchedules;
import org.springframework.aot.hint.annotation.Reflective;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
//@Repeatable(ArenaSchedules.class)
@Reflective
public @interface ArenaScheduled {

    String SCHEDULER_NAME = "ArenaScheduler";


    String cron() default "";

    String zone() default "";

    long fixedDelay() default -1L;

    String fixedDelayString() default "";

    long fixedRate() default -1L;

    String fixedRateString() default "";

    long initialDelay() default -1L;

    String initialDelayString() default "";

    TimeUnit timeUnit() default TimeUnit.MILLISECONDS;

}
