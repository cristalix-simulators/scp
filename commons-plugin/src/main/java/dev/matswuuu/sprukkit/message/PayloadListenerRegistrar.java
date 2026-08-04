package dev.matswuuu.sprukkit.message;

import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.message.exception.MessageDeserializationException;
import dev.matswuuu.sprukkit.message.validator.PayloadValidator;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PayloadListenerRegistrar {

    Set<PayloadValidator> validators;
    MessageService messageService;
    AbstractSpringPlugin plugin;

    private boolean validateMessage(Player player, String channel, Object message) {
        for (var validator : validators) {
            if (!validator.isValid(player, channel, message)) return false;
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    public <T> void register(PayloadListener<T> listener) {
        var channel = listener.getChannel();
        var type = (Class<T>) listener.getResolvableType()
                .as(PayloadListener.class)
                .getGeneric(0)
                .toClass();
        var targetDeserializer = listener.getDeserializerClass();

        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, channel, (_, player, data) -> {
            T message;

            try {
                var buffer = new AdvancedByteBuf(data);

                if (targetDeserializer != null) {
                    message = messageService.parseMessage(buffer, targetDeserializer, type);
                } else {
                    message = messageService.parseMessage(buffer, type);
                }
            } catch (MessageDeserializationException e) {
                log.error("Failed to deserialize message for player {}, channel {}", player.getUniqueId(), channel, e);
                return;
            }

            if (!validateMessage(player, channel, message)) return;

            // todo: add data logs
            try {
                log.debug("Received a payload message for channel '{}' from player '{}' with data '{}'",
                        channel, player.getUniqueId(), Arrays.toString(data));
                listener.onMessage(player, message);
            } catch (Throwable e) {
                log.error("Unexpected exception occurred invoking message listener {}", listener.getClass(), e);
            }
        });
    }

}
