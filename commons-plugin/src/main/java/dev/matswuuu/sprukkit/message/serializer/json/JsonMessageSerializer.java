package dev.matswuuu.sprukkit.message.serializer.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import dev.matswuuu.sprukkit.message.exception.MessageSerializationException;
import dev.matswuuu.sprukkit.message.serializer.MessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class JsonMessageSerializer implements MessageSerializer {

    ObjectMapper objectMapper;

    @Override
    public boolean canSerialize(Object object) {
        var type = object.getClass();
        return type.isAnnotationPresent(JsonPayload.class);
    }

    @Override
    public byte[] serialize(Object object) throws MessageSerializationException {
        try {
            var writer = objectMapper.writerFor(object.getClass());
            return writer.writeValueAsBytes(object);
        } catch (JsonProcessingException e) {
            throw new MessageSerializationException(e);
        }
    }

}
