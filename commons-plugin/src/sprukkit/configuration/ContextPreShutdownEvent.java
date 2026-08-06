package dev.matswuuu.sprukkit.configuration;

import org.springframework.context.ApplicationEvent;

/**
 * Вызывается в onDisable, то есть при выключении плагина.
 *
 * @see dev.matswuuu.sprukkit.AbstractSpringPlugin#onDisable()
 */
public final class ContextPreShutdownEvent extends ApplicationEvent {

    public ContextPreShutdownEvent(Object source) {
        super(source);
    }

}