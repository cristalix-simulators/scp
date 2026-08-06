package dev.matswuuu.sprukkit.event;

import dev.matswuuu.sprukkit.event.listener.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Lazy;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Autowired, @Lazy})
public class EventListenerBeanPostProcessor implements BeanPostProcessor {

    EventListenerRegistrar eventListenerRegistrar;

    @Nullable
    @Override
    public Object postProcessAfterInitialization(@NotNull Object bean,
                                                 @NotNull String beanName) throws BeansException {
        if (bean instanceof EventListener<?, ?> listener) {
            eventListenerRegistrar.register(listener);
        }

        return bean;
    }

}
