package dev.matswuuu.sprukkit.command.annotations.completer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface Completer {

    /**
     * @return Класс TabCompleter'а
     */
    Class<?> value();

}
