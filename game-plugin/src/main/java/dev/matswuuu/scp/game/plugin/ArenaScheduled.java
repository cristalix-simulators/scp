package dev.matswuuu.scp.game.plugin;

import org.springframework.aot.hint.annotation.Reflective;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
//@Repeatable(ArenaSchedules.class)
@Reflective
public @interface ArenaScheduled {

    String type();

    String name();

    long fixedRate() default -1L;

    long initialDelay() default -1L;

    TimeUnit timeUnit() default TimeUnit.MILLISECONDS;

}
