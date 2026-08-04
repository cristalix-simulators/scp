package dev.matswuuu.sprukkit.command;

import dev.matswuuu.sprukkit.command.annotations.ArgName;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.NotArg;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.experimental.UtilityClass;
import org.bukkit.command.CommandSender;
import org.springframework.core.annotation.AnnotationUtils;

import java.lang.reflect.Parameter;

@UtilityClass
public class CommandUtil {

    public boolean isRequiredParameter(Parameter parameter) {
        return AnnotationUtils.getAnnotation(parameter, NotArg.class) == null &&
                AnnotationUtils.getAnnotation(parameter, DefaultValue.class) == null;
    }

    public String getArgName(Parameter parameter) {
        return parameter.isAnnotationPresent(ArgName.class) ?
                I18n.of(parameter.getAnnotation(ArgName.class).value()) : parameter.getName();
    }

    public boolean hasPermissions(CommandSender sender, RegisteredCommand command) {
        if (command == null) return true;

        for (var permission : command.getPermissions())
            if (!sender.hasPermission(permission)) return false;

        return true;
    }

}
