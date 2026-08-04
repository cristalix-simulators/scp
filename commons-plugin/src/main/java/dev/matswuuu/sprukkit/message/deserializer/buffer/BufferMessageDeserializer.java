package dev.matswuuu.sprukkit.message.deserializer.buffer;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import dev.matswuuu.sprukkit.message.annotations.buffer.BufferDeserializer;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.exception.MessageDeserializationException;
import dev.matswuuu.sprukkit.message.serializer.buffer.BufferMessageSerializer;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BufferMessageDeserializer implements MessageDeserializer {

    Map<Class<?>, BufferDelegateDeserializer> delegateDeserializerMap;

    public BufferMessageDeserializer(Set<BufferDelegateDeserializer> delegateDeserializers) {
        this.delegateDeserializerMap = new HashMap<>();
        for (var delegateDeserializer : delegateDeserializers) {
            this.delegateDeserializerMap.put(delegateDeserializer.getClass(), delegateDeserializer);
        }
    }

    @Override
    public boolean canDeserialize(Class<?> type) {
        return type.isAnnotationPresent(BufferPayload.class);
    }

    @Override
    public <T> T deserialize(AdvancedByteBuf buffer, Class<T> type) throws MessageDeserializationException {
        try {
            var instance = type.getDeclaredConstructor().newInstance();
            var fields = BufferMessageSerializer.getFields(type);

            for (var field : fields) {
                var annotation = field.getAnnotation(BufferDeserializer.class);
                var serializerClass = annotation == null ? DefaultBufferDelegateDeserializer.class : annotation.value();
                var serializer = delegateDeserializerMap.get(serializerClass);
                if (serializer == null) {
                    throw new RuntimeException("Serializer %s not found".formatted(serializerClass));
                }

                var object = serializer.deserialize(field, buffer);
                ReflectionUtils.makeAccessible(field);
                ReflectionUtils.setField(field, instance, object);
            }

            return instance;
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new MessageDeserializationException(e);
        }
    }

}
