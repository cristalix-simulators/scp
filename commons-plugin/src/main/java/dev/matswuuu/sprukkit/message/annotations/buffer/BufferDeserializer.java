package dev.matswuuu.sprukkit.message.annotations.buffer;

import dev.matswuuu.sprukkit.message.deserializer.buffer.BufferDelegateDeserializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface BufferDeserializer {

    Class<? extends BufferDelegateDeserializer> value();

}
