package dev.matswuuu.sprukkit.modtransfer.bytebuf.handler;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufReadContext;

/**
 * Класс, отвечающий за преобразование {@link AdvancedByteBuf}
 * в объект, класс которого указан в generic
 */
public interface ByteBufReader<T> extends ByteBufHandler<T> {

    T read(ByteBufReadContext context, AdvancedByteBuf source);

}
