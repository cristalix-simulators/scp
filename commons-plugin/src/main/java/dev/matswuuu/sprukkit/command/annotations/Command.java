package dev.matswuuu.sprukkit.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация, используемая для отметки команды
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Command {

    /**
     * @return Псевдонимы команды
     */
    String[] aliases();

    /**
     * Используется в {@link dev.matswuuu.sprukkit.command.base.help.HelpCommand}
     * @return Описание команды
     */
    String description() default "";

    /**
     * @return Список необходимых разрешений для
     * использования команды
     */
    String[] permissions() default {};

    /**
     * @return Сообщение, которое будет отправлено,
     * если отправитель не имеет одного из разрешений
     */
    String permissionMessage() default "sprukkit.command.no-permission";

    /**
     * @return true - если команда может выполняться
     * напрямую, т.е. не является командой-родителем
     */
    boolean executable() default true;

}
