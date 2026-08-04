package dev.matswuuu.sprukkit.configuration;

import org.springframework.context.ApplicationEvent;

/**
 * Вызывается в onEnable после инициализации Spring context.
 *
 * @see dev.matswuuu.sprukkit.AbstractSpringPlugin#onEnable()
 */
public class PluginInitializedEvent extends ApplicationEvent {

    public PluginInitializedEvent(Object source) {
        super(source);
    }

}