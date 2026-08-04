package dev.matswuuu.sprukkit.modtransfer.bytebuf;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufHandler;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufReader;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ByteBufHandlerService {

    ByteBufReadContext readContext = new ByteBufReadContext();
    ByteBufWriteContext writeContext = new ByteBufWriteContext();

    @Autowired
    public void register(List<ByteBufHandler<?>> handlers) {
        handlers.forEach(this::registerHandler);
    }

    public void registerHandler(ByteBufHandler<?> handler) {
        if (handler instanceof ByteBufReader<?> byteBufReader) {
            readContext.registerHandler(byteBufReader);
        }
        if (handler instanceof ByteBufWriter<?> byteBufWriter) {
            writeContext.registerHandler(byteBufWriter);
        }
    }

    public <T> T read(AdvancedByteBuf byteBuf, Class<T> type) {
        return readContext.read(byteBuf, type);
    }

    public void write(AdvancedByteBuf byteBuf, Object source) {
        if (source instanceof Collection<?> collection) {
            writeContext.write(byteBuf, collection.size());
            for (var element : collection)
                writeContext.write(byteBuf, element);
        } else if (source instanceof Map<?, ?> map) {
            writeContext.write(byteBuf, map.size());
            for (var e : map.entrySet()) {
                writeContext.write(byteBuf, e.getKey());
                writeContext.write(byteBuf, e.getValue());
            }
        } else
            writeContext.write(byteBuf, source);
    }

    public void write(AdvancedByteBuf byteBuf, Class<?> targetType, Object source) {
        writeContext.write(byteBuf, targetType, source);
    }

}
