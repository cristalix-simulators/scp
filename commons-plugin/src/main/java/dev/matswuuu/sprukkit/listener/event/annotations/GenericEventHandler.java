package dev.matswuuu.sprukkit.listener.event.annotations;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Улучшенный аналог {@link org.bukkit.event.EventHandler}
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface GenericEventHandler {

    /**
     * @return true если будут вызываться наследованные ивенты
     */
    boolean inheritedEvents() default false;

    /**
     * @return Массив интерфейсов. Используются для
     * фильтрации ивентов
     */
    Class<?>[] interfaces() default {};

    EventPriority priority() default EventPriority.NORMAL;

    boolean ignoreCancelled() default false;

}
