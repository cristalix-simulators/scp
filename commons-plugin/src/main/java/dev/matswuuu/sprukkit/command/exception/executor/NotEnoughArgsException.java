package dev.matswuuu.sprukkit.command.exception.executor;

import dev.matswuuu.sprukkit.command.exception.sender.SenderCommandException;

public class NotEnoughArgsException extends SenderCommandException {

    public NotEnoughArgsException(String consoleMessage) {
        super(consoleMessage, "sprukkit.command.not-enough-args");
    }

}
