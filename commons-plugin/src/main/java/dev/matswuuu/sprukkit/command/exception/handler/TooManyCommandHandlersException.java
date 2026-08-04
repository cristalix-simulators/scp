package dev.matswuuu.sprukkit.command.exception.handler;

import dev.matswuuu.sprukkit.command.exception.CommandException;

public class TooManyCommandHandlersException extends CommandException {

    public TooManyCommandHandlersException(String message) {
        super(message);
    }

}
