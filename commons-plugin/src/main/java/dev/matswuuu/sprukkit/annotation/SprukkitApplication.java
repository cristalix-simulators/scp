package dev.matswuuu.sprukkit.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация, которая вешается на класс, наследующий {@link dev.matswuuu.sprukkit.plugin.AbstractSpringPlugin}.
 * Используется для инициализации Spring context.
 * @see dev.matswuuu.sprukkit.plugin.AbstractSpringPlugin
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SprukkitApplication {

    /**
     * @return Главный класс с @SpringBootApplication
     *
     * @see org.springframework.boot.autoconfigure.SpringBootApplication
     */
    Class<?> value();

}
