package dev.matswuuu.sprukkit.command.exception.executor;

import dev.matswuuu.sprukkit.command.exception.sender.SenderCommandException;

public class IllegalSenderException extends SenderCommandException {

    public IllegalSenderException(String consoleMessage) {
        super(consoleMessage, "sprukkit.command.can-not-use");
    }

}
