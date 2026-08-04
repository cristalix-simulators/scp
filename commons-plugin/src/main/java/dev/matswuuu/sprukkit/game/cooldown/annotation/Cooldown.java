package dev.matswuuu.sprukkit.game.cooldown.annotation;

import dev.matswuuu.sprukkit.game.player.GamePlayer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * Использует AspectJ.
 * Используется для проверки на кулдаун.
 * Метод должен иметь объект {@link org.bukkit.command.CommandSender}
 * или {@link GamePlayer},
 * отмеченный {@link dev.matswuuu.sprukkit.command.annotations.validation.Sender}
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Cooldown {

    /**
     * @return Задержка
     */
    long value();

    /**
     * @return ID кулдауна
     */
    String id();

    /**
     * @return Система времени
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * Если {@link String#isBlank()} сообщение не будет отправлено.
     * @return Сообщение, которое будет отправлено,
     * если кулдаун не прошел
     */
    String message() default "sprukkit.command.cooldown";

}
