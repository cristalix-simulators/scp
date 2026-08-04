package dev.matswuuu.sprukkit.message.exception;

public class MessageDeserializationException extends Exception {

    public MessageDeserializationException() {
        super();
    }

    public MessageDeserializationException(String message) {
        super(message);
    }

    public MessageDeserializationException(String message, Throwable cause) {
        super(message, cause);
    }

    public MessageDeserializationException(Throwable cause) {
        super(cause);
    }

}
