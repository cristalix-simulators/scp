package dev.matswuuu.sprukkit.command.exception.completer;

import dev.matswuuu.sprukkit.command.exception.CommandException;

public class TooManyCommandTabCompletersException extends CommandException {

    public TooManyCommandTabCompletersException(String message) {
        super(message);
    }

}
