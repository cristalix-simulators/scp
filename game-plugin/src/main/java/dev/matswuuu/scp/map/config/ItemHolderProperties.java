package dev.matswuuu.scp.map.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemHolderProperties {

    @Min(1)
    private int defaultAmount;
    @NotEmpty
    private Map<String, Integer> itemsPerTake;
    @DurationMin(millis = 1)
    private Duration takeCooldown;

    public int getItemsPerTake(String itemName) {
        return itemsPerTake.getOrDefault(itemName, defaultAmount);
    }

}
