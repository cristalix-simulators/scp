package dev.matswuuu.sprukkit.command.executor.args.validation.impl;

import dev.matswuuu.sprukkit.command.annotations.validation.Range;
import dev.matswuuu.sprukkit.command.executor.args.validation.CommandArgValidator;
import dev.matswuuu.sprukkit.command.executor.args.validation.impl.util.NumberValidatorUtil;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;

@Component
public class NumberRangeCommandArgValidator implements CommandArgValidator<Number> {

    /**
     * @param object Валидируемое число
     * @return true - если число входит в указанный диапазон
     */
    @Override
    public boolean isValid(Parameter parameter, Number object) {
        var annotation = parameter.getAnnotation(Range.class);
        return NumberValidatorUtil.isValidValue(
                object.doubleValue(), annotation.min(), annotation.max(), annotation.strict()
        );
    }

}
