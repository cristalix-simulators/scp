package dev.matswuuu.sprukkit.command;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import dev.matswuuu.sprukkit.AbstractSpringPlugin;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.SubCommand;
import dev.matswuuu.sprukkit.command.exception.handler.CommandHandlerNotFoundException;
import dev.matswuuu.sprukkit.command.exception.handler.TooManyCommandHandlersException;
import dev.matswuuu.sprukkit.command.executor.CommandExecutor;
import dev.matswuuu.sprukkit.command.tabcompleter.CommandTabCompleter;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.reflect.MethodUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CommandHandlerRegistrar {

    CommandMap commandMap = Bukkit.getCommandMap();
    ApplicationContext context;
    AbstractSpringPlugin plugin;
    CommandManager commandManager;
    CommandExecutor commandExecutor;
    CommandTabCompleter commandTabCompleter;

    @PostConstruct
    public void registerCommands() {
        for (var bean : context.getBeansWithAnnotation(Command.class).values()) {
            var annotation = AopProxyUtils.ultimateTargetClass(bean).getAnnotation(Command.class);
            registerCommand(of(annotation, bean, new HashSet<>()));
        }
    }

    private void registerCommand(RegisteredCommand command) {
        commandManager.registerCommand(command);

        var commandName = command.getName();
        var pluginCommand = new PluginCommand(commandName, plugin);
        pluginCommand.setAliases(command.getAliases());
        pluginCommand.setExecutor(commandExecutor);
        pluginCommand.setTabCompleter(commandTabCompleter);
        commandMap.register(commandName, pluginCommand);
    }

    private Method getCommandHandlerMethod(Command annotation, Object command) {
        if (!annotation.executable()) return null;

        var commandClass = AopProxyUtils.ultimateTargetClass(command);
        var executionMethods = MethodUtils.getMethodsWithAnnotation(commandClass, CommandHandler.class);

        if (executionMethods.length > 1) {
            throw new TooManyCommandHandlersException(
                    "Too many annotated methods with @CommandHandler on %s".formatted(commandClass.getName()));
        } else if (executionMethods.length == 0) {
            throw new CommandHandlerNotFoundException(
                    "@CommandHandler annotation not found on %s".formatted(commandClass.getName()));
        }

        var method = executionMethods[0];
        method.setAccessible(true);
        return method;
    }

    private List<RegisteredCommand> getSubCommands(Object parent, Set<String> methodNamesExclude) {
        var parentClass = AopProxyUtils.ultimateTargetClass(parent);
        var commands = new ArrayList<RegisteredCommand>();

        var beans = Iterables.concat(
                context.getBeansWithAnnotation(Command.class).values(),
                context.getBeansWithAnnotation(SubCommand.class).values()
        );
        for (var bean : beans) {
            var beanClass = AopProxyUtils.ultimateTargetClass(bean);

            if (beanClass.isAnnotationPresent(SubCommand.class)) {
                var annotation = beanClass.getAnnotation(SubCommand.class);
                if (annotation.parent() == parentClass)
                    commands.add(of(annotation.value(), bean, methodNamesExclude));
            }

            for (var method : MethodUtils.getMethodsWithAnnotation(beanClass, SubCommand.class)) {
                var annotation = method.getAnnotation(SubCommand.class);
                var methodName = method.getName();
                if (annotation.parent() == parentClass && !methodNamesExclude.contains(methodName)) {
                    method.setAccessible(true);
                    methodNamesExclude.add(methodName);
                    commands.add(of(annotation.value(), bean, method,
                            getSubCommands(beanClass, methodNamesExclude)));
                }
            }
        }

        return commands;
    }

    private RegisteredCommand of(Command annotation,
                                 Object handler,
                                 Method executionMethod,
                                 List<RegisteredCommand> subCommands
    ) {
        var aliases = Lists.newArrayList(annotation.aliases());
        var commandName = aliases.removeFirst();

        return new RegisteredCommand(
                commandName,
                annotation.description(),
                annotation.permissions(),
                annotation.permissionMessage(),
                aliases,
                handler,
                subCommands,
                executionMethod
        );
    }

    private RegisteredCommand of(Command annotation, Object handler,
                                 Set<String> methodNamesExclude) {
        return of(annotation, handler, getCommandHandlerMethod(annotation, handler),
                getSubCommands(handler, methodNamesExclude));
    }

}
