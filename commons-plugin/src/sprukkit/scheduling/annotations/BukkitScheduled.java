package dev.matswuuu.sprukkit.scheduling.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface BukkitScheduled {

	long fixedRate() default -1;

	long fixedDelay() default -1;

//	long initialDelay() default -1;

	TimeUnit timeUnit() default TimeUnit.MILLISECONDS;

    boolean async() default false;

}
