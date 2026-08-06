package dev.matswuuu.sprukkit.command.annotations.validation;

import dev.matswuuu.sprukkit.command.executor.args.validation.impl.StringLengthCommandArgValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Используется для проверки на минимальную, максимальную длину.
 */
@ValidateWith(
        value = StringLengthCommandArgValidator.class,
        errorMessage = "sprukkit.command.validator.out-of-length"
)
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface Length {

    long min() default 1;

    long max() default Long.MAX_VALUE;

    boolean strict() default false;

}
