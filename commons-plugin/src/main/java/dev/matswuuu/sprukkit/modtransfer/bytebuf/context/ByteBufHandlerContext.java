package dev.matswuuu.sprukkit.modtransfer.bytebuf.context;

import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufHandler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class ByteBufHandlerContext<T extends ByteBufHandler<?>> {

    List<T> handlers = new ArrayList<>();

    public void registerHandler(T handler) {
        Assert.notNull(handler, "Handler cannot be null");
        handlers.add(handler);
    }

    @NotNull
    public T getHandler(Object source) {
        return handlers.stream()
                .filter(handler -> handler.match(source))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("No handler found for type: %s".formatted(source.getClass()))
                );
    }

}
