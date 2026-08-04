package dev.matswuuu.sprukkit.message.listener;

import dev.matswuuu.sprukkit.event.message.MessageReceivedEvent;
import dev.matswuuu.sprukkit.message.Message;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationListener;

public interface MessageListener<T extends Message> extends ApplicationListener<MessageReceivedEvent<T>> {

    String getChannel();

    void onPacketReceived(T message);

    @Override
    default void onApplicationEvent(@NotNull MessageReceivedEvent<T> event) {
        onPacketReceived(event.getPacket());
    }

}
