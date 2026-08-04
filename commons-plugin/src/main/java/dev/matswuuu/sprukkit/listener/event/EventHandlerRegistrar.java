package dev.matswuuu.sprukkit.listener.event;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Warning;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.SimplePluginManager;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventHandlerRegistrar {

    AbstractSpringPlugin plugin;
    @Qualifier("eventClasses")
    Collection<Class<Event>> eventClasses;

    public void createRegisteredListeners(Object listener, @NotNull Collection<Method> methods) {
        var server = plugin.getServer();

        for (var method : methods) {
            var checkClass = method.getParameterTypes()[0];
            if (method.getParameterTypes().length != 1 || !Event.class.isAssignableFrom(checkClass)) {
                log.error("Invalid @GenericEventHandler method signature: {}", method.toGenericString());
                continue;
            }

            var eventClass = checkClass.asSubclass(Event.class);
            method.setAccessible(true);

            for (Class<?> clazz = eventClass; Event.class.isAssignableFrom(clazz); clazz = clazz.getSuperclass()) {
                if (!clazz.isAnnotationPresent(Deprecated.class)) continue;

                var warning = clazz.getAnnotation(Warning.class);
                var warningState = server.getWarningState();
                if (!warningState.printFor(warning)) break;

                log.warn("Has registered a listener for {} on method \"{}\", but the event is Deprecated. \"{}\"",
                        clazz.getName(),
                        method.toGenericString(),
                        (warning != null && !warning.reason().isEmpty()) ?
                                warning.reason() : "Server performance will be affected",
                        warningState == Warning.WarningState.ON ? new AuthorNagException(null) : null
                );
                break;
            }

            registerListeners(listener, method);
        }
    }

    @SuppressWarnings("unchecked")
    private void registerListeners(Object listener, Method executionMethod) {
        var annotation = executionMethod.getAnnotation(GenericEventHandler.class);
        var interfaces = annotation.interfaces();
        var eventType = ResolvableType.forMethodParameter(executionMethod, 0);
        var eventClass = (Class<? extends Event>) eventType.toClass();
        var ignoreCancelled = annotation.ignoreCancelled();

        var matchedEvents = eventClasses.stream()
                .filter(e -> (annotation.inheritedEvents() ? eventClass.isAssignableFrom(e) : e == eventClass) &&
                        (interfaces.length == 0 || Arrays.equals(e.getInterfaces(), interfaces)))
                .toList();

        var pluginManager = (SimplePluginManager) Bukkit.getPluginManager();
        var executor = new GenericEventExecutor(listener, eventType, matchedEvents, executionMethod, ignoreCancelled);

        for (var type : matchedEvents) {
            var registeredListener = new RegisteredListener(
                    new Listener() {}, executor, annotation.priority(), plugin, ignoreCancelled);
            pluginManager.getEventListeners(type).register(registeredListener);
        }
    }

}
