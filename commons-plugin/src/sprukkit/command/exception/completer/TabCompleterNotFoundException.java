package dev.matswuuu.sprukkit.command.exception.completer;

import dev.matswuuu.sprukkit.command.exception.CommandException;

public class TabCompleterNotFoundException extends CommandException {

    public TabCompleterNotFoundException(String message) {
        super(message);
    }

}
