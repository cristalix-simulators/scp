package dev.matswuuu.scp.plugin.item.configuration;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Value;
import org.springframework.validation.annotation.Validated;

@Validated
public record InventoryItem(@NotBlank String itemId,
                            @Min(1) int amount) {

}
