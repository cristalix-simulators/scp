package dev.matswuuu.sprukkit.message.listener;

import dev.matswuuu.sprukkit.message.Message;
import dev.matswuuu.sprukkit.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MethodMessageListener<T extends Message> implements MessageListener<T> {

    MessageHandler annotation;
    Consumer<T> consumer;

    @Override
    public String getChannel() {
        return annotation.value();
    }

    @Override
    public void onPacketReceived(T packet) {
        consumer.accept(packet);
    }

}
