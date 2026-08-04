package dev.matswuuu.sprukkit.command.exception.sender;

import dev.matswuuu.sprukkit.command.exception.CommandException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class SenderCommandException extends CommandException {

    String senderErrorMessage;

    public SenderCommandException(String consoleMessage, String senderErrorMessage) {
        super(consoleMessage);
        this.senderErrorMessage = senderErrorMessage;
    }

}
