package dev.matswuuu.scp.util;

import java.util.function.Function;

/**
 * A {@link Function} that allows throwing checked exceptions.
 *
 * @param <T> input type
 * @param <R> result type
 */
@FunctionalInterface
public interface ThrowingFunction<T, R> extends Function<T, R> {

    /**
     * Applies this function, allowing checked exceptions to be thrown.
     */
    R applyWithException(T t) throws Exception;

    /**
     * Applies this function and wraps checked exceptions in a
     * {@link RuntimeException}.
     */
    @Override
    default R apply(T t) {
        try {
            return applyWithException(t);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Applies this function and uses the given exception mapper when an
     * exception occurs.
     */
    default R apply(T t, Function<Exception, RuntimeException> exceptionMapper) {
        try {
            return applyWithException(t);
        }
        catch (Exception ex) {
            throw exceptionMapper.apply(ex);
        }
    }
}