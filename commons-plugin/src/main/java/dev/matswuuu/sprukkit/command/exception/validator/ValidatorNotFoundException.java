package dev.matswuuu.sprukkit.command.exception.validator;

import dev.matswuuu.sprukkit.command.exception.CommandException;

public class ValidatorNotFoundException extends CommandException {

    public ValidatorNotFoundException(String message) {
        super(message);
    }

}
