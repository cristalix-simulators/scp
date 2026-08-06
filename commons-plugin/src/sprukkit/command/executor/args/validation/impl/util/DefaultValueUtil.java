package dev.matswuuu.sprukkit.command.executor.args.validation.impl.util;

import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Класс со значениями, которые будут использоваться,
 * если отправитель не ввел аргумент, отмеченный
 * {@link dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue}
 */
@UtilityClass
public class DefaultValueUtil {

    public final Map<Class<?>, Object> VALUES = new HashMap<>(){{
        put(byte.class, 0);
        put(Byte.class, 0);
        put(short.class, 0);
        put(Short.class, 0);
        put(int.class, 0);
        put(Integer.class, 0);
        put(long.class, 0);
        put(Long.class, 0);
        put(float.class, 0);
        put(Float.class, 0);
        put(double.class, 0);
        put(Double.class, 0);
        put(boolean.class, false);
        put(Boolean.class, false);
        put(char.class, '\u0000');
        put(Character.class, '\u0000');
        put(String.class, "");
        put(Collection.class, new ArrayList<>());
        put(Map.class, new HashMap<>());
    }};

    @SuppressWarnings("unchecked")
    public <T> T getValue(Class<?> objectClass) {
        return (T) VALUES.get(objectClass);
    }

}
