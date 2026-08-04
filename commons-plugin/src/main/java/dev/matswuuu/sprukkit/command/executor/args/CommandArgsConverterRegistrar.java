
package dev.matswuuu.sprukkit.command.executor.args;

import com.destroystokyo.paper.console.TerminalConsoleCommandSender;
import dev.matswuuu.sprukkit.command.RegisteredCommand;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.NotArg;
import dev.matswuuu.sprukkit.command.exception.executor.IllegalSenderException;
import dev.matswuuu.sprukkit.command.executor.args.validation.CommandArgValidatorRegistrar;
import dev.matswuuu.sprukkit.command.executor.args.validation.impl.util.DefaultValueUtil;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CommandArgsConverterRegistrar {

    public static final Object EMPTY_SENDER = new Object();

    DefaultConversionService conversionService;
    CommandArgValidatorRegistrar commandArgValidatorRegistrar;

    @Autowired
    public void addDefaultPlayerConverters(DefaultConversionService conversionService) {
        conversionService.addConverter(String.class, Player.class, Bukkit::getPlayerExact);
        conversionService.addConverter(Player.class, Player.class, source -> source);
        conversionService.addConverter(CommandSender.class, CommandSender.class, source -> source);
        conversionService.addConverter(CommandSender.class, Player.class, source -> (Player) source);
        conversionService.addConverter(TerminalConsoleCommandSender.class, CommandSender.class, source -> source);
        conversionService.addConverter(GamePlayer.class, CommandSender.class, GamePlayer::getPlayer);
        conversionService.addConverter(UUID.class, CommandSender.class, Bukkit::getPlayer);
        conversionService.addConverter(String.class, Duration.class, Duration::parse);
    }

    public List<Object> getArgsObjects(CommandSender sender, RegisteredCommand command, List<String> args) {
        return new ArrayList<>(){{
            var senderObject = convertSender(sender, command.getSenderParameter());
            if (senderObject != EMPTY_SENDER) add(senderObject);

            addAll(convertArgs(args, command.getParameters()));
        }};
    }

    private List<Object> convertArgs(List<String> args, List<Parameter> parameters) {
        parameters = parameters.stream()
                .filter(p -> AnnotationUtils.getAnnotation(p, NotArg.class) == null)
                .toList();

        var argsObjects = new ArrayList<>();
        for (int i = 0; i < parameters.size(); i++) {
            var parameter = parameters.get(i);
            var type = parameter.getType();

            Object arg;
            if (i < args.size()) {
                arg = conversionService.convert(args.get(i), type);
            } else {
                arg = parameter.isAnnotationPresent(DefaultValue.class) ?
                        DefaultValueUtil.getValue(type) : null;
            }

            commandArgValidatorRegistrar.validateArg(parameter, arg);
            argsObjects.add(arg);
        }

        return argsObjects;
    }

    public Object convertSender(CommandSender sender, Parameter parameter) {
        if (parameter == null) return EMPTY_SENDER;

        var type = parameter.getType();
        if (!(sender instanceof Player) && type.isAssignableFrom(GamePlayer.class)) {
            throw new IllegalSenderException(
                    "Illegal sender type %s for parameter %s".formatted(sender.getClass().getName(), type));
        } else if (!type.isAssignableFrom(sender.getClass()) && !GamePlayer.class.isAssignableFrom(type)) {
            throw new IllegalSenderException(
                    "Illegal sender type %s for parameter %s".formatted(sender.getClass().getName(), type));
        }

        var senderObject = conversionService.convert(sender, type);
        commandArgValidatorRegistrar.validateArg(parameter, senderObject);
        return senderObject;
    }

}
