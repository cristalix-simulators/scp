package dev.matswuuu.sprukkit.listener.event;

import dev.matswuuu.sprukkit.commons.util.LambdaUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericField;
import dev.matswuuu.sprukkit.util.GenericUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.EventExecutor;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.core.ResolvableType;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GenericEventExecutor implements EventExecutor {

    List<Class<?>> generics;
    Collection<Class<Event>> events;
    Consumer<Event> consumer;
    boolean ignoreCancelled;

    @SneakyThrows
    public GenericEventExecutor(Object listener, ResolvableType eventType,
                                Collection<Class<Event>> events,
                                Method method, boolean ignoreCancelled) {
        generics = GenericUtil.getAllGenericTypes(eventType);
        this.events = events;
        this.ignoreCancelled = ignoreCancelled;
        method.setAccessible(true);
        this.consumer = LambdaUtil.createConsumer(listener, method);
    }

    // do not use listener from method because it's always null
    @SneakyThrows
    @Override
    public void execute(Listener __, Event event) {
        if (event instanceof Cancellable cancellable &&
                cancellable.isCancelled() && !ignoreCancelled) return;
        if (!events.contains(event.getClass())) return;

        var clazz = AopProxyUtils.ultimateTargetClass(event);
        var fields = FieldUtils.getFieldsListWithAnnotation(clazz, GenericField.class);

        if (fields.size() == generics.size()) {
            for (int i = 0; i < fields.size(); i++) {
                var field = fields.get(i);
                field.setAccessible(true);
                var fieldGeneric = field.get(event);
                if (fieldGeneric == null) continue;

                var generic = generics.get(i);
                if (generic != Object.class && !generic.isAssignableFrom(fieldGeneric.getClass())) return;
            }
        }

        consumer.accept(event);
    }

}
