package dev.matswuuu.sprukkit.modtransfer.bytebuf.context;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufHandler;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.util.Assert;

/**
 * Контекст со всеми зарегистрированными {@link ByteBufWriter}
 * Используется для преобразования объекта в {@link AdvancedByteBuf}
 * с использованием зарегистрированных ByteBufWriter'ов
 */
public class ByteBufWriteContext extends ByteBufHandlerContext<ByteBufWriter<?>> {

    public void write(AdvancedByteBuf byteBuf, Object source) {
        Assert.notNull(byteBuf, "Byte buffer cannot be null");
        Assert.notNull(source, "Source cannot be null");

        var handler = getHandler(source);
        handler.write(this, byteBuf, source);
    }

    public void write(AdvancedByteBuf byteBuf, Class<?> targetType, Object source) {
        Assert.notNull(byteBuf, "Byte buffer cannot be null");
        Assert.notNull(targetType, "Target type cannot be null");
        Assert.notNull(source, "Source cannot be null");

        for (var handler : handlers) {
            if (ByteBufHandler.match(handler.getGenericClass(), targetType)) {
                handler.write(this, byteBuf, source);
                return;
            }
        }
    }

}
