package dev.matswuuu.sprukkit.message.serializer;

import dev.matswuuu.sprukkit.message.exception.MessageSerializationException;

public interface MessageSerializer {

    boolean canSerialize(Object object);

    byte[] serialize(Object object) throws MessageSerializationException;

}
