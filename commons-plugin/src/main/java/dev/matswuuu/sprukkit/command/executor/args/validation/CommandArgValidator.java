package dev.matswuuu.sprukkit.command.executor.args.validation;

import java.lang.reflect.Parameter;

/**
 * Интерфейс, используемый для валидации аргументов
 */
public interface CommandArgValidator<T> {

    boolean isValid(Parameter parameter, T object);

    @SuppressWarnings("unchecked")
    default boolean checkValidity(Parameter parameter, Object object) {
        return isValid(parameter, (T) object);
    }

}
