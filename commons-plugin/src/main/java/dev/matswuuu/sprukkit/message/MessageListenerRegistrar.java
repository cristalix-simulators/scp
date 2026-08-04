package dev.matswuuu.sprukkit.message;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.annotation.message.ByteBufConstructor;
import dev.matswuuu.sprukkit.event.message.MessageReceivedEvent;
import dev.matswuuu.sprukkit.message.listener.MessageListener;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.ByteBufHandlerService;
import jakarta.validation.Validator;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MessageListenerRegistrar {

    AbstractSpringPlugin plugin;
    ByteBufHandlerService byteBufHandlerService;
    ConfigurableApplicationContext context;
    Validator validator;

    private Constructor<?> getConstructor(Class<?> listenerClass) {
        var packetClass = Arrays.stream(ResolvableType.forType(listenerClass).getInterfaces())
                .filter(v -> MessageListener.class.isAssignableFrom(v.toClass()))
                .findFirst()
                .orElseThrow()
                .getGeneric(0)
                .toClass();

        var constructors = packetClass.getConstructors();
        if (constructors.length == 1) return constructors[0];

        var annotatedConstructors = Arrays.stream(constructors)
                .filter(c -> c.isAnnotationPresent(ByteBufConstructor.class))
                .toList();
        Assert.state(annotatedConstructors.size() == 1,
                "Event class can not have @ByteBufConstructor more than one");

        return annotatedConstructors.getFirst();
    }

    private Message parseMessage(Constructor<?> constructor,
                                 Player player,
                                 AdvancedByteBuf byteBuf) {
        var argsObjects = new ArrayList<>();
        for (var type : constructor.getParameterTypes()) {
            if (type == Player.class) argsObjects.add(player);
            else argsObjects.add(byteBufHandlerService.read(byteBuf, type));
        }

        try {
            return (Message) constructor.newInstance(argsObjects.toArray());
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            log.error("Error during creating event class", e);
            return null;
        }
    }

    public void register(MessageListener<?> listener) {
        var channel = listener.getChannel();
        var constructor = getConstructor(listener.getClass());

        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, channel, (_, player, data) -> {
            Message message = null;
            try {
                message = parseMessage(constructor, player, new AdvancedByteBuf(data));
            } catch (IllegalArgumentException e) {
                log.error("Error during message handling for channel {}", channel, e);
            }

            if (message == null) return;

            var violations = validator.validate(message);
            if (violations.isEmpty()) {
                context.publishEvent(new MessageReceivedEvent<>(message));
            } else {
                log.error("Message validation from {} failed. Channel: {}, violations {}",
                        player.getUniqueId(), channel, violations);
            }
        });
    }

}
