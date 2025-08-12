package dev.matswuuu.scp.game.map.item.holder.configuration;

import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties("scp.map.item-holder")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemHolderConfiguration {

    @Min(1)
    int defaultAmount;
    Map<String, Integer> itemsPerTake;
    Duration takeCooldown;

    public int getItemsPerTake(String itemName) {
        return itemsPerTake.getOrDefault(itemName, defaultAmount);
    }

}
