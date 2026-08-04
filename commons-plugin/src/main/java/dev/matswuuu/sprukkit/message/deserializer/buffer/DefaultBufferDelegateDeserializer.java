package dev.matswuuu.sprukkit.message.deserializer.buffer;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import org.apache.commons.lang3.ClassUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;

@Component
public class DefaultBufferDelegateDeserializer implements BufferDelegateDeserializer {

    @Override
    public Object deserialize(Field field, AdvancedByteBuf buffer) {
        var type = ClassUtils.primitiveToWrapper(field.getType());
        var reader = buffer.getReadSuppliers().get(type);
        return reader.get();
    }

}
