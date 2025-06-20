package dev.matswuuu.scp.plugin.item.configuration;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;

@Validated
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class InventoryItem {

    @NotBlank
    String itemId;
    @Min(1)
    int amount;
    @Max(1)
    @Min(0)
    double probability = 1;

}
