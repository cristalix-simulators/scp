package dev.matswuuu.sprukkit.message.exception;

public class MessageSerializationException extends Exception {

    public MessageSerializationException() {
        super();
    }

    public MessageSerializationException(String message) {
        super(message);
    }

    public MessageSerializationException(String message, Throwable cause) {
        super(message, cause);
    }

    public MessageSerializationException(Throwable cause) {
        super(cause);
    }

}
