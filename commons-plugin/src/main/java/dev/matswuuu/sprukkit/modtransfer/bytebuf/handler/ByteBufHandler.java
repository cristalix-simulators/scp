package dev.matswuuu.sprukkit.modtransfer.bytebuf.handler;

import org.apache.commons.lang3.ClassUtils;
import org.springframework.core.ResolvableType;

import java.util.HashMap;
import java.util.Map;

public interface ByteBufHandler<T> {

    Map<Class<?>, Class<?>> CACHE = new HashMap<>();

    static boolean match(Class<?> target, Object source) {
        var sourceClass = source instanceof Class<?> clazz ? clazz : source.getClass();
        var sourceType = ClassUtils.primitiveToWrapper(sourceClass);
        return target.isAssignableFrom(sourceType);
    }

    default boolean match(Object source) {
        return match(getGenericClass(), source);
    }

    default Class<?> getGenericClass() {
        var clazz = getClass();
        return CACHE.computeIfAbsent(clazz, _ ->
                ResolvableType.forClass(clazz)
                        .as(ByteBufHandler.class)
                        .getGeneric(0)
                        .toClass()
        );
    }

}
