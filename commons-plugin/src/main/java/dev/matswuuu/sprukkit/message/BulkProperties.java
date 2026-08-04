package dev.matswuuu.sprukkit.message;

import lombok.Value;

import java.util.concurrent.TimeUnit;

@Value
public class BulkProperties {

    public static final long MIN_PERIOD = 500;

    long period;
    TimeUnit timeUnit = TimeUnit.MILLISECONDS;

    public static BulkPropertiesBuilder builder() {
        return new BulkPropertiesBuilder();
    }

    long getMillis() {
        return timeUnit.toMillis(period);
    }

    public static class BulkPropertiesBuilder {

        private long period;
        private TimeUnit timeUnit = TimeUnit.MILLISECONDS;

        public BulkPropertiesBuilder period(long period) {
            this.period = period;
            return this;
        }

        public BulkPropertiesBuilder timeUnit(TimeUnit timeUnit) {
            this.timeUnit = timeUnit;
            return this;
        }

        public BulkProperties build() {
            if (timeUnit.toMillis(period) < MIN_PERIOD) {
                throw new IllegalArgumentException("period must be at least %s".formatted(MIN_PERIOD));
            }

            return new BulkProperties(period);
        }

    }

}
