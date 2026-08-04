package dev.matswuuu.sprukkit.message;

import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.ResolvableType;
import org.springframework.core.ResolvableTypeProvider;

public interface PayloadListener<T> extends ResolvableTypeProvider {

    @NotNull
    @Override
    default ResolvableType getResolvableType() {
        return ResolvableType.forClass(getClass());
    }

    default Class<? extends MessageDeserializer> getDeserializerClass() {
        return null;
    }

    String getChannel();

    void onMessage(Player player, T payload);

}
