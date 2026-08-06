package dev.matswuuu.sprukkit.command.executor.args.validation;

import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.command.annotations.validation.ValidateWith;
import dev.matswuuu.sprukkit.command.exception.argument.InvalidArgumentException;
import dev.matswuuu.sprukkit.command.exception.executor.NotEnoughArgsException;
import dev.matswuuu.sprukkit.command.exception.validator.ValidatorNotFoundException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CommandArgValidatorRegistrar {

    Map<Class<?>, CommandArgValidator<?>> validators = new HashMap<>();

    @Autowired
    public void registerValidators(Set<CommandArgValidator<?>> validators) {
        this.validators.putAll(validators.stream().collect(
                Collectors.toMap(CommandArgValidator::getClass, v -> v)));
    }

    public boolean validate(Parameter parameter, Object arg) {
        var annotation = AnnotationUtils.getAnnotation(parameter, ValidateWith.class);
        if (annotation == null) return true;

        var validatorClass = annotation.value();
        if (!validators.containsKey(validatorClass))
            throw new ValidatorNotFoundException(
                    "Validator not found for type %s".formatted(validatorClass.getName()));

        return validators.get(validatorClass).checkValidity(parameter, arg);
    }

    public void validateArgsAmount(List<Parameter> parameters, int size) {
        var nullableParametersAmount = parameters.stream()
                .filter(p -> p.isAnnotationPresent(DefaultValue.class) ||
                        p.isAnnotationPresent(Sender.class))
                .count();

        var requiredParametersAmount = parameters.size() - nullableParametersAmount;
        if (size < requiredParametersAmount) throw new NotEnoughArgsException("Not enough args");
    }

    @SuppressWarnings("ConstantConditions")
    public void validateArg(Parameter parameter, Object arg) {
        var annotation = AnnotationUtils.getAnnotation(parameter, ValidateWith.class);
        if (!validate(parameter, arg)) {
            throw new InvalidArgumentException(
                    "Invalid argument for parameter %s".formatted(parameter.getType().getName()),
                    annotation.errorMessage()
            );
        }
    }

}
