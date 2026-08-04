package dev.matswuuu.sprukkit.modtransfer.bytebuf.context;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufReader;
import org.springframework.util.Assert;

/**
 * Контекст со всеми зарегистрированными {@link ByteBufReader}
 * Используется для преобразования {@link AdvancedByteBuf}
 * в указанный тип объекта с использованием зарегистрированного
 * ByteBufReader'а с таким же типом
 */
public class ByteBufReadContext extends ByteBufHandlerContext<ByteBufReader<?>> {

    @SuppressWarnings("unchecked")
    public <T> T read(AdvancedByteBuf byteBuf, Class<T> clazz) {
        Assert.notNull(clazz, "Class cannot be null");
        var handler = getHandler(clazz);
        return (T) handler.read(this, byteBuf);
    }

}
