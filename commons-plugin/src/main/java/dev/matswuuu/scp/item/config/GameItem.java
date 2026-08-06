package dev.matswuuu.scp.item.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class GameItem {

    @NotBlank
    String itemId;
    @Min(1)
    int amount;
    @Max(1)
    @Min(0)
    double probability = 1;

}
