package dev.matswuuu.sprukkit.command.exception.executor;

import dev.matswuuu.sprukkit.command.exception.CommandException;

public class TooManySendersException extends CommandException {

    public TooManySendersException(String message) {
        super(message);
    }

}
