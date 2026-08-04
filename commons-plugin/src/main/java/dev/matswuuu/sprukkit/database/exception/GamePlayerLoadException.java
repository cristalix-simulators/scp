package dev.matswuuu.sprukkit.database.exception;

public class GamePlayerLoadException extends Exception {

    public GamePlayerLoadException() {
        super();
    }

    public GamePlayerLoadException(String message) {
        super(message);
    }

    public GamePlayerLoadException(String message, Throwable cause) {
        super(message, cause);
    }

    public GamePlayerLoadException(Throwable cause) {
        super(cause);
    }
}
