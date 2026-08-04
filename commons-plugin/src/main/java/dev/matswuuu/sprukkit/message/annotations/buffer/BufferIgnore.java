package dev.matswuuu.sprukkit.message.annotations.buffer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Используется для отметки полей, которые не будут сериализованы
 * в ByteBuf
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface BufferIgnore {

}
