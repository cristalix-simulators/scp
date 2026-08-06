package dev.matswuuu.sprukkit.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация, используемая для отметки дочерних команд
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SubCommand {

    /**
     * @return Класс команды-родителя
     */
    Class<?> parent();

    Command value();

}
