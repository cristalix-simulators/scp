package dev.matswuuu.sprukkit.listener.event;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.reflect.MethodUtils;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Collection;

@Component("oldEventListenerBeanPostProcessor")
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Autowired, @Lazy})
public class EventListenerBeanPostProcessor implements BeanPostProcessor {

    EventHandlerRegistrar eventHandlerRegistrar;

    public Object postProcessBeforeInitialization(@NotNull Object bean,
                                                  @NotNull String beanName) throws BeansException {
        var listenerClass = AopProxyUtils.ultimateTargetClass(bean);

        var methods = getExecutionMethods(listenerClass);
        if (!methods.isEmpty())
            eventHandlerRegistrar.createRegisteredListeners(bean, methods);

        return bean;
    }

    private Collection<Method> getExecutionMethods(Class<?> listenerClass) {
        var methods = MethodUtils.getMethodsListWithAnnotation(listenerClass, GenericEventHandler.class);
        methods.removeIf(method -> method.isBridge() || method.isSynthetic());

        for (var method : methods) {
            var parameterTypes = method.getParameterTypes();
            if (parameterTypes.length != 1 || !Event.class.isAssignableFrom(parameterTypes[0])) {
                log.error("Incorrect parameters for method {}", method.toGenericString());
                Bukkit.shutdown();
            }
        }

        return methods;
    }

}
