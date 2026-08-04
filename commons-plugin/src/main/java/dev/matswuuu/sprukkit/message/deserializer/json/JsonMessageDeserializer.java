package dev.matswuuu.sprukkit.message.deserializer.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import dev.matswuuu.sprukkit.message.deserializer.MessageDeserializer;
import dev.matswuuu.sprukkit.message.exception.MessageDeserializationException;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class JsonMessageDeserializer implements MessageDeserializer {

    ObjectMapper objectMapper;

    @Override
    public boolean canDeserialize(Class<?> type) {
        return type.isAnnotationPresent(JsonPayload.class);
    }

    @Override
    public <T> T deserialize(AdvancedByteBuf buffer, Class<T> type) throws MessageDeserializationException {
        try {
            var length = buffer.readableBytes();
            var bytes = new byte[length];
            buffer.readBytes(bytes);
            return objectMapper.readValue(bytes, type);
        } catch (IOException e) {
            throw new MessageDeserializationException(e);
        }
    }

}
