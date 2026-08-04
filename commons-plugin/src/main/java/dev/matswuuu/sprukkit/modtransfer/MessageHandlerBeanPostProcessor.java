package dev.matswuuu.sprukkit.modtransfer;

import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.reflect.MethodUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Autowired, @Lazy})
public class MessageHandlerBeanPostProcessor implements BeanPostProcessor {

    MessageHandlerRegistrar messageHandlerRegistrar;

    @Override
    public Object postProcessAfterInitialization(@NotNull Object bean,
                                                 @NotNull String beanName) throws BeansException {
        var listenerClass = AopProxyUtils.ultimateTargetClass(bean);
        var methods = MethodUtils.getMethodsWithAnnotation(listenerClass, MessageHandler.class);
        for (var method : methods) {
            messageHandlerRegistrar.registerChannel(bean, method);
        }

        return bean;
    }

}
