package dev.matswuuu.sprukkit.message;

import dev.matswuuu.sprukkit.commons.util.LambdaUtil;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import dev.matswuuu.sprukkit.message.listener.MethodMessageListener;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Lazy;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.Method;
import java.util.function.Consumer;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Autowired, @Lazy})
public class MessageListenerBeanPostProcessor implements BeanPostProcessor {

    MessageListenerRegistrar messageListenerRegistrar;

    @SneakyThrows
    private <T extends Message> MessageListener<T> createListener(Object listener, Method method) {
        var types = method.getParameterTypes();
        Assert.state(types.length != 1, "Listener must have only 1 parameter");

        Consumer<T> consumer = LambdaUtil.createConsumer(listener, method);
        var annotation = method.getAnnotation(MessageHandler.class);
        return new MethodMessageListener<>(annotation, consumer);
    }

    @Nullable
    @Override
    public Object postProcessAfterInitialization(@NotNull Object bean,
                                                 @NotNull String beanName) throws BeansException {
        var targetClass = AopProxyUtils.ultimateTargetClass(bean);

        if (bean instanceof MessageListener<?> listener) {
            messageListenerRegistrar.register(listener);
        }

//        var methods = MethodUtils.getMethodsWithAnnotation(targetClass, MessageHandler.class);
//        for (var method : methods) {
//            var listener = createMessageListener(bean, method);
//            packetListenerRegistrar.register(listener);
//        }

        return bean;
    }

}
