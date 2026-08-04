package dev.matswuuu.sprukkit.command.annotations.validation;

import dev.matswuuu.sprukkit.command.executor.args.validation.CommandArgValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация, используемая для отметки валидатора
 * для этого параметра
 */
@Target({ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidateWith {

    /**
     * @return Класс валидатора
     */
    Class<? extends CommandArgValidator<?>> value();

    /**
     * @return Сообщение, которое будет отправлено, если
     * аргумент не прошел валидацию
     */
    String errorMessage() default "sprukkit.command.error";

}
