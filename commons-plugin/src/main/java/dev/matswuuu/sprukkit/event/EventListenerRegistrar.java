package dev.matswuuu.sprukkit.event;

import com.google.common.collect.Sets;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.configuration.event.EventConfiguration;
import dev.matswuuu.sprukkit.event.caller.EventListenerCaller;
import dev.matswuuu.sprukkit.event.listener.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.event.*;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.RegisteredListener;
import org.bukkit.plugin.SimplePluginManager;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.lang.reflect.Modifier;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings({"rawtypes", "unchecked"})
public class EventListenerRegistrar {

    AbstractSpringPlugin plugin;
    EventConfiguration eventConfiguration;
    Set<EventListenerCaller> callers;

    private Collection<Class<?>> getGenerics(EventListener<?, ?> listener) {
        var listenerClass = AopProxyUtils.ultimateTargetClass(listener)
                .asSubclass(EventListener.class);
        var typeParameters = listenerClass.getTypeParameters();

        List<Class<?>> generics = new ArrayList<>();
        for (var typeVar : typeParameters) {
            for (var bound : typeVar.getBounds()) {
                if (bound instanceof Class clazz) {
                    generics.add(clazz);
                }
            }
        }

        return generics;
    }

    private Collection<Class<?>> getEventClasses(EventListener<?, ?> listener) {
        var eventType = ResolvableType.forInstance(listener)
                .as(EventListener.class).getGeneric(0);
        var eventClass = eventType.toClass();
        var generics = getGenerics(listener);
        var classes = Sets.<Class<?>>newHashSet(eventClass);

        if (eventType.getType() instanceof TypeVariable<?>) {
            var subClasses = AbstractSpringPlugin.SCAN_RESULT
                    .getSubclasses(eventClass.getName())
                    .filter(classInfo ->
                            generics.stream().allMatch(generic ->
                                    generic.isInterface() ? classInfo.implementsInterface(generic) : classInfo.extendsSuperclass(generic))
                    )
                    .loadClasses();
            classes.addAll(subClasses);
        }

        return classes.stream()
                .filter(c -> !Modifier.isAbstract(c.getModifiers()))
                .toList();
    }

    /**
     * Gets original bean (Not proxy)
     */
    @SneakyThrows
    private EventListener getTarget(EventListener<?, ?> listener) {
        if (AopUtils.isAopProxy(listener) && listener instanceof Advised) {
            return  (EventListener) ((Advised) listener).getTargetSource().getTarget();
        } else {
            return listener;
        }
    }

    public void register(EventListener listener, EventExecutor executor) {
        listener = getTarget(listener);

        var eventClasses = getEventClasses(listener);
        var pluginManager = (SimplePluginManager) Bukkit.getPluginManager();
        var priority = listener.getPriority();
        var ignoringCancelled = listener.isIgnoringCancelled();
        var listenerIgnoredEvents = listener.getIgnoredEvents();
        var globalIgnoredEvents = eventConfiguration.getExclude();

        for (var eventClass : eventClasses) {
            var eventName = eventClass.getName();
            if (listenerIgnoredEvents.contains(eventName) || globalIgnoredEvents.contains(eventName)) {
                log.debug("Excluding event {} from registration", eventClass);
                continue;
            }

            var registeredListener = new RegisteredListener(
                    new Listener() {}, executor, priority, plugin, ignoringCancelled
            );

            var handlerList = pluginManager.getEventListeners((Class<? extends Event>) eventClass);
            handlerList.register(registeredListener);
        }
    }

    private EventListenerCaller getCaller(Class<? extends EventListener> listenerClass) {
        for (var caller : callers) {
            if (caller.getListenerClass().isAssignableFrom(listenerClass)) return caller;
        }

        throw new IllegalArgumentException("No caller found for %s".formatted(listenerClass));
    }

    public void register(EventListener listener) {
        var caller = getCaller(listener.getClass());

        var executor = new EventExecutor() {
            @Override
            public void execute(Listener __, Event event) {
                var bukkitEvent = new BukkitEvent(event);
                try {
                    listener._onEvent(bukkitEvent);

                    caller.call(listener, bukkitEvent);
                } catch (ClassCastException ignored) {
                }
            }
        };
        register(listener, executor);
    }

}
