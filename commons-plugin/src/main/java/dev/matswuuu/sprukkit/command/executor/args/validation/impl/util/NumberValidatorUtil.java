package dev.matswuuu.sprukkit.command.executor.args.validation.impl.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class NumberValidatorUtil {

    /**
     * @param value Значение
     * @param min Минимальное значение
     * @param max Максимальное значение
     * @param strict Строго равно
     * @return true - если число входит в указан
     * диапазон, false - если нет
     */
    public boolean isValidValue(double value, double min, double max, boolean strict) {
        if (strict) return value > min && value < max;
        else return value >= min && value <= max;
    }

    public boolean isValidValue(double value, double min, double max) {
        return isValidValue(value, min, max, false);
    }

}
