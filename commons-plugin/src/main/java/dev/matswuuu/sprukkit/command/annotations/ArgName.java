package dev.matswuuu.sprukkit.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Используется для отметки имение аргумента,
 * которое используется в {@link dev.matswuuu.sprukkit.command.base.help.HelpCommand}
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface ArgName {

    String value();

}
