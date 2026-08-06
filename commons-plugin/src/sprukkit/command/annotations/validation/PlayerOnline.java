package dev.matswuuu.sprukkit.command.annotations.validation;

import dev.matswuuu.sprukkit.command.executor.args.validation.impl.NullCommandArgValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Используется для проверки на null.
 */
@ValidateWith(
        value = NullCommandArgValidator.class,
        errorMessage = "sprukkit.command.validator.player-offline"
)
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface PlayerOnline {

}
