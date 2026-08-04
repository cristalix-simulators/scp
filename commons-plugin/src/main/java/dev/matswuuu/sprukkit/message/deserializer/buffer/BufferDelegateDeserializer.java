package dev.matswuuu.sprukkit.message.deserializer.buffer;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;

import java.lang.reflect.Field;

public interface BufferDelegateDeserializer {

    Object deserialize(Field field, AdvancedByteBuf buffer);

}
