package dev.matswuuu.sprukkit.command.exception.handler;

import dev.matswuuu.sprukkit.command.exception.CommandException;

public class CommandHandlerNotFoundException extends CommandException {

    public CommandHandlerNotFoundException(String message) {
        super(message);
    }

}
