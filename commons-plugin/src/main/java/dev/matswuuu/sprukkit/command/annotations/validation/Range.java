package dev.matswuuu.sprukkit.command.annotations.validation;

import dev.matswuuu.sprukkit.command.executor.args.validation.impl.NumberRangeCommandArgValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Используется для проверки на минимальное, максимальное значение.
 */
@ValidateWith(
        value = NumberRangeCommandArgValidator.class,
        errorMessage = "sprukkit.command.validator.out-of-range"
)
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface Range {

    double min() default Double.MIN_VALUE;

    double max() default Double.MAX_VALUE;

    boolean strict() default false;

}
