package dev.matswuuu.sprukkit.annotation.scheduling;

import org.springframework.scheduling.annotation.Async;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Async("unsafeTaskScheduler")
public @interface UnsafeBukkitSync {

}
