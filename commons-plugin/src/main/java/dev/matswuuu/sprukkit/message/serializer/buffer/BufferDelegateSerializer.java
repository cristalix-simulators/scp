package dev.matswuuu.sprukkit.message.serializer.buffer;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;

public interface BufferDelegateSerializer {

    AdvancedByteBuf serialize(Object object);

}
