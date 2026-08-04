package dev.matswuuu.sprukkit.event.message;

import dev.matswuuu.sprukkit.message.Message;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEvent;
import org.springframework.core.ResolvableType;
import org.springframework.core.ResolvableTypeProvider;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class MessageReceivedEvent<T extends Message>
        extends ApplicationEvent implements ResolvableTypeProvider {

    public MessageReceivedEvent(Object source) {
        super(source);
    }

    @SuppressWarnings("unchecked")
    public T getPacket() {
        return (T) source;
    }

    @Override
    public ResolvableType getResolvableType() {
        return ResolvableType.forClassWithGenerics(
                getClass(),
                ResolvableType.forInstance(source)
        );
    }

}
