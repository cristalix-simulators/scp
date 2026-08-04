package dev.matswuuu.sprukkit.command.exception;

public abstract class CommandException extends RuntimeException {

    public CommandException(String message) {
        super(message);
    }

}
