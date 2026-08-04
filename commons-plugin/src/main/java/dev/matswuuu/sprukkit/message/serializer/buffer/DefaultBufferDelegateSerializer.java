package dev.matswuuu.sprukkit.message.serializer.buffer;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

@Component
public class DefaultBufferDelegateSerializer implements BufferDelegateSerializer {

    public static boolean canSerialize(Class<?> type) {
        if (Collection.class.isAssignableFrom(type)) return true;
        if (Map.class.isAssignableFrom(type)) return true;
        if (new AdvancedByteBuf().getWriteFunctions().get(type) != null) return true;
        return false;
    }

    @Override
    public AdvancedByteBuf serialize(Object object) {
        var buffer = new AdvancedByteBuf();

        if (object instanceof Collection<?> collection) {
            var type = ResolvableType.forInstance(object)
                    .as(Collection.class)
                    .getGeneric(0).toClass();
            buffer.writeInt(collection.size());

            var writer = buffer.getWriteFunctions().get(type);
            buffer.writeCollection(collection, writer::apply);
        } else if (object instanceof Map<?, ?> map) {
            buffer.writeMap(map);
        } else {
            var writer = buffer.getWriteFunctions().get(object.getClass());
            writer.apply(object);
        }

        return buffer;
    }

}
