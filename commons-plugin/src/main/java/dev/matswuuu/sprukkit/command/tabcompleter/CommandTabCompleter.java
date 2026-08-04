package dev.matswuuu.sprukkit.command.tabcompleter;

import com.google.common.collect.Lists;
import dev.matswuuu.sprukkit.command.CommandManager;
import dev.matswuuu.sprukkit.command.CommandUtil;
import dev.matswuuu.sprukkit.command.RegisteredCommand;
import dev.matswuuu.sprukkit.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.command.annotations.completer.CompleterHandler;
import dev.matswuuu.sprukkit.command.annotations.completer.TabCompleter;
import dev.matswuuu.sprukkit.command.exception.completer.TabCompleterNotFoundException;
import dev.matswuuu.sprukkit.command.exception.completer.TooManyCommandTabCompletersException;
import dev.matswuuu.sprukkit.command.executor.args.CommandArgsConverterRegistrar;
import dev.matswuuu.sprukkit.command.tabcompleter.impl.EmptyCompleterHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.reflect.MethodUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CommandTabCompleter implements org.bukkit.command.TabCompleter {

    Map<Class<?>, Object> completers = new HashMap<>();
    ApplicationContext context;
    CommandManager commandManager;
    CommandArgsConverterRegistrar commandArgsConverterRegistrar;

    @PostConstruct
    public void registerCompleters() {
        for (var bean : context.getBeansWithAnnotation(TabCompleter.class).values())
            completers.put(bean.getClass(), bean);
    }

    private Method getTabCompleterMethod(Class<?> completerClass) {
        var executionMethods = MethodUtils.getMethodsWithAnnotation(completerClass, CompleterHandler.class);

        if (executionMethods.length > 1) {
            throw new TooManyCommandTabCompletersException(
                    "Too many annotated methods with @CompleterHandler on %s".formatted(completerClass.getName()));
        } else if (executionMethods.length == 0) {
            throw new TabCompleterNotFoundException(
                    "@CompleterHandler annotation not found on %s".formatted(completerClass.getName()));
        }

        var method = executionMethods[0];
        method.setAccessible(true);
        return method;
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] argsArray) {
        var args = Lists.newArrayList(argsArray);
        var parentCommand = commandManager.getRegisteredCommand(alias);
        var registeredCommand = parentCommand.getSubCommand(args);

        if (!registeredCommand.isExecutable()) {
            return registeredCommand.getSubCommands().values().stream()
                    .filter(c -> CommandUtil.hasPermissions(sender, c))
                    .map(RegisteredCommand::getName)
                    .toList();
        }

        var commandParameters = registeredCommand.getParameters();
        var senderParameter = registeredCommand.getSenderParameter();
        var index = args.size() - (senderParameter == null ? 0 : 1);
        if (index >= commandParameters.size()) return List.of();

        var argParameter = commandParameters.get(index);
        var handlerClass = argParameter.isAnnotationPresent(Completer.class) ?
                argParameter.getAnnotation(Completer.class).value() : EmptyCompleterHandler.class;

        var completer = completers.get(handlerClass);
        var method = getTabCompleterMethod(completer.getClass());
        var parameters = method.getParameters();
        if (parameters.length > 2)
            throw new UnsupportedOperationException("Too many arguments in method annotated with @CompleterHandler");

        var argsObjects = Arrays.stream(parameters)
                .map(p -> p.getType() == String[].class ?
                        args.toArray(String[]::new) : commandArgsConverterRegistrar.convertSender(sender, senderParameter))
                .filter(v -> v.getClass() != Object.class)
                .toArray();

        return (List<String>) method.invoke(completer, argsObjects);
    }

}
