package dev.matswuuu.sprukkit.command.executor.args.validation.impl;

import dev.matswuuu.sprukkit.command.annotations.validation.Length;
import dev.matswuuu.sprukkit.command.executor.args.validation.CommandArgValidator;
import dev.matswuuu.sprukkit.command.executor.args.validation.impl.util.NumberValidatorUtil;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;

@Component
public class StringLengthCommandArgValidator implements CommandArgValidator<String> {

    /**
     * @param object Валидируемая строка
     * @return true - если длина строки входит в указанный диапазон
     */
    @Override
    public boolean isValid(Parameter parameter, String object) {
        var annotation = parameter.getAnnotation(Length.class);
        return NumberValidatorUtil.isValidValue(
                object.length(), annotation.min(), annotation.max(), annotation.strict()
        );
    }

}
