package dev.matswuuu.sprukkit.command;

import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Класс с зарегистрированной командой
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RegisteredCommand {

    String name;
    String description;
    String[] permissions;
    String permissionMessage;
    List<String> aliases;
    Object handler;
    Map<String, RegisteredCommand> subCommands;
    Method executionMethod;
    List<Parameter> parameters;
    Parameter senderParameter;

    @Setter(AccessLevel.PRIVATE)
    @NonFinal
    RegisteredCommand parent;

    @NonFinal
    String usageMessage;

    public RegisteredCommand(String name, String description, String[] permissions,
                             String permissionMessage, List<String> aliases, Object handler,
                             List<RegisteredCommand> subCommands, Method executionMethod) {
        this.name = name;
        this.description = description;
        this.permissions = permissions;
        this.permissionMessage = permissionMessage;
        this.aliases = aliases;
        this.handler = handler;
        this.subCommands = subCommands.stream().collect(
                Collectors.toMap(RegisteredCommand::getName, v -> v));
        this.executionMethod = executionMethod;
        this.parameters = executionMethod == null ?
                new ArrayList<>() : Arrays.stream(executionMethod.getParameters()).collect(Collectors.toList());
        this.senderParameter = parameters.stream()
                .filter(p -> p.isAnnotationPresent(Sender.class))
                .findAny()
                .orElse(null);
        parameters.remove(senderParameter);

        for (var subCommand : subCommands)
            subCommand.setParent(this);
    }

    public String getUsageMessage(RegisteredCommand parent) {
        if (usageMessage != null) return usageMessage;

        var parentNames = new ArrayList<String>();

        var builder = new StringBuilder("/");
        var p = parent;
        while (p != null && !p.equals(this)) {
            parentNames.add(p.getName());
            p = p.getParent();
        }

        for (var name : parentNames.reversed())
            builder.append(name).append(" ");

        builder.append(name);

        var args = new ArrayList<>();
        args.add(builder.toString());
        for (var parameter : parameters) {
            var argName = CommandUtil.getArgName(parameter);
            var i18n = CommandUtil.isRequiredParameter(parameter) ?
                    I18n.of("sprukkit.command.required-parameter", argName) :
                    I18n.of("sprukkit.command.additional-parameter", argName);
            args.add(i18n);
        }

        this.usageMessage = I18n.of("sprukkit.command.command-usage", args.toArray());
        return usageMessage;
    }

    public boolean isExecutable() {
        return executionMethod != null;
    }

    public RegisteredCommand getSubCommand(List<String> args) {
        if (!args.isEmpty() && subCommands.containsKey(args.getFirst())) {
            var arg = args.removeFirst();
            return subCommands.get(arg).getSubCommand(args);
        } else return this;
    }

    public void execute(List<Object> args) throws InvocationTargetException, IllegalAccessException {
        executionMethod.invoke(handler, args.toArray());
    }

}
