package dev.matswuuu.sprukkit.command.exception.argument;

import dev.matswuuu.sprukkit.command.exception.sender.SenderCommandException;

public class InvalidArgumentException extends SenderCommandException {

    public InvalidArgumentException(String consoleMessage, String senderErrorMessage) {
        super(consoleMessage, senderErrorMessage);
    }

}
