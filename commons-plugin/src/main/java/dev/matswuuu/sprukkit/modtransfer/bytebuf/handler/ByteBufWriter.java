package dev.matswuuu.sprukkit.modtransfer.bytebuf.handler;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;

/**
 * Класс, отвечающий за преобразование объекта, класс которого
 * указан в generic, в {@link AdvancedByteBuf}
 */
public interface ByteBufWriter<T> extends ByteBufHandler<T> {

    void write(ByteBufWriteContext context, T source, AdvancedByteBuf byteBuf);

    @SuppressWarnings("unchecked")
    default void write(ByteBufWriteContext context, AdvancedByteBuf byteBuf, Object source) {
        write(context, (T) source, byteBuf);
    }

}
