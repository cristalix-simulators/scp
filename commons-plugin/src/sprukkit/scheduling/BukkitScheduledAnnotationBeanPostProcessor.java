package dev.matswuuu.sprukkit.scheduling;

import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.reflect.MethodUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BukkitScheduledAnnotationBeanPostProcessor implements BeanPostProcessor {

    MethodHandles.Lookup lookup = MethodHandles.lookup();
    BukkitScheduledRegistrar scheduledRegistrar;

    @SneakyThrows
    @Override
    public Object postProcessAfterInitialization(Object bean,
                                                 @NotNull String beanName) throws BeansException {
        var methods = MethodUtils.getMethodsWithAnnotation(bean.getClass(), BukkitScheduled.class);
        for (var method : methods) {
            method.setAccessible(true);
            var mh = lookup.unreflect(method);
            var annotation = method.getAnnotation(BukkitScheduled.class);
            scheduledRegistrar.register(bean, mh, annotation);
        }

        return bean;
    }

}
