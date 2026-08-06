package dev.matswuuu.scp.target.configuration;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.bukkit.entity.EntityType;

@Data
public class TargetEntityProperties {

    @NotBlank
    private String name;
    @NotBlank
    private String location;
    @NotNull
    private EntityType entityType;
    @Min(1)
    private int maxHealth;

}
