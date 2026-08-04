package dev.matswuuu.sprukkit.message.serializer.buffer;

import dev.matswuuu.sprukkit.message.annotations.BufferPayload;
import dev.matswuuu.sprukkit.message.annotations.buffer.BufferIgnore;
import dev.matswuuu.sprukkit.message.annotations.buffer.BufferSerializer;
import dev.matswuuu.sprukkit.message.serializer.MessageSerializer;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BufferMessageSerializer implements MessageSerializer {

    Map<Class<?>, BufferDelegateSerializer> delegateSerializerMap;

    public BufferMessageSerializer(Set<BufferDelegateSerializer> delegateSerializers) {
        this.delegateSerializerMap = new HashMap<>();
        for (var delegateSerializer : delegateSerializers) {
            this.delegateSerializerMap.put(delegateSerializer.getClass(), delegateSerializer);
        }
    }

    public static List<Field> getFields(Class<?> clazz) {
        var fields = FieldUtils.getAllFieldsList(clazz);
        fields.removeIf(field -> field.isAnnotationPresent(BufferIgnore.class));
        return fields;
    }

    @Override
    public boolean canSerialize(Object object) {
        var clazz = object.getClass();
        return clazz.isAnnotationPresent(BufferPayload.class);
    }

    @Override
    public byte[] serialize(Object object) {
        var buffer = new AdvancedByteBuf();
        var fields = getFields(object.getClass());

        for (var field : fields) {
            var annotation = field.getAnnotation(BufferSerializer.class);
            var serializerClass = annotation == null ? DefaultBufferDelegateSerializer.class : annotation.value();
            var serializer = delegateSerializerMap.get(serializerClass);
            if (serializer == null) {
                throw new RuntimeException("Serializer %s not found".formatted(serializerClass));
            }

            var bytes = serializer.serialize(object).readBytes();
            buffer.writeBytes(bytes);
        }

        return buffer.readBytes();
    }

}
