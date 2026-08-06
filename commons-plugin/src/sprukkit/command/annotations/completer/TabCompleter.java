package dev.matswuuu.sprukkit.command.annotations.completer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Используется, для отметки класса, в котором
 * есть {@link CompleterHandler}
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface TabCompleter {

}
