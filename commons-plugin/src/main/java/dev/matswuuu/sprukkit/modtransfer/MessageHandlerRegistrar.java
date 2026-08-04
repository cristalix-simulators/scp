package dev.matswuuu.sprukkit.modtransfer;

import com.google.common.collect.Lists;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Collection;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MessageHandlerRegistrar {

    AbstractSpringPlugin plugin;
    DefaultConversionService conversionService;
    ByteBufHandlerService byteBufHandlerService;

    private Parameter getSenderParameter(Collection<Parameter> parameters) {
        return parameters.stream()
                .filter(p -> p.isAnnotationPresent(Sender.class))
                .findFirst()
                .orElse(null);
    }

    public void registerChannel(Object listener, Method method) {
        method.setAccessible(true);
        var annotation = method.getAnnotation(MessageHandler.class);
        var parameters = Lists.newArrayList(method.getParameters());

        var senderParameter = getSenderParameter(parameters);
        parameters.remove(senderParameter);

        var senderType = senderParameter == null ? null : senderParameter.getType();
        var parameterTypes = parameters.stream()
                .map(Parameter::getType)
                .toList();

        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, annotation.value(), (_, player, data) -> {
            try {
                var argsObjects = new ArrayList<>();
                if (senderType != null) argsObjects.add(conversionService.convert(player, senderType));

                var byteBuf = new AdvancedByteBuf(data);
                for (var type : parameterTypes) {
                    argsObjects.add(byteBufHandlerService.read(byteBuf, type));
                }

                method.invoke(listener, argsObjects.toArray());
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException(e);
            }
        });
    }

}
