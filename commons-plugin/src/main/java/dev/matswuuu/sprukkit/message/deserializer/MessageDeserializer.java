package dev.matswuuu.sprukkit.message.deserializer;

import dev.matswuuu.sprukkit.message.exception.MessageDeserializationException;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;

public interface MessageDeserializer {

    boolean canDeserialize(Class<?> type);

    <T> T deserialize(AdvancedByteBuf buffer, Class<T> type) throws MessageDeserializationException;

}
