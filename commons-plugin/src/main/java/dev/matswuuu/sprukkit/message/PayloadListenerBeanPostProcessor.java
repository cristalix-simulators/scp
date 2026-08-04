package dev.matswuuu.sprukkit.message;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Lazy)
public class PayloadListenerBeanPostProcessor implements BeanPostProcessor {

    PayloadListenerRegistrar listenerRegistrar;

    @Override
    public Object postProcessAfterInitialization(@NotNull Object bean,
                                                 @NotNull String beanName) throws BeansException {
        if (bean instanceof PayloadListener<?> listener) {
            listenerRegistrar.register(listener);
        }

        return bean;
    }

}
