package dev.matswuuu.sprukkit.command.executor.args.validation.impl;

import dev.matswuuu.sprukkit.command.executor.args.validation.CommandArgValidator;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;

@Component
public class NullCommandArgValidator implements CommandArgValidator<Object> {

    /**
     * @param object Валидируемый объект
     * @return true - если объект не null
     */
    @Override
    public boolean isValid(Parameter parameter, Object object) {
        return object != null;
    }

}
